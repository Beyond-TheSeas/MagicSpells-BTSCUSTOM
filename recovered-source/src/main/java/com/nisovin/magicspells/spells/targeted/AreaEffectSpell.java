/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.NumberConversions
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.Vector;

public class AreaEffectSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private List<Subspell> spells;
    private List<String> spellNames = this.getConfigStringList("spells", null);
    private final int maxTargets = this.getConfigInt("max-targets", 0);
    private final double cone = this.getConfigDouble("cone", 0.0);
    private double vRadius = this.getConfigDouble("vertical-radius", 5.0);
    private double hRadius = this.getConfigDouble("horizontal-radius", 10.0);
    private final double vRadiusSquared;
    private final double hRadiusSquared;
    private final boolean pointBlank = this.getConfigBoolean("point-blank", true);
    private final boolean circleShape = this.getConfigBoolean("circle-shape", false);
    private final boolean useProximity = this.getConfigBoolean("use-proximity", false);
    private final boolean failIfNoTargets = this.getConfigBoolean("fail-if-no-targets", true);
    private final boolean reverseProximity = this.getConfigBoolean("reverse-proximity", false);
    private final boolean spellSourceInCenter = this.getConfigBoolean("spell-source-in-center", false);

    public AreaEffectSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.vRadius > (double)MagicSpells.getGlobalRadius()) {
            this.vRadius = MagicSpells.getGlobalRadius();
        }
        if (this.hRadius > (double)MagicSpells.getGlobalRadius()) {
            this.hRadius = MagicSpells.getGlobalRadius();
        }
        this.vRadiusSquared = this.vRadius * this.vRadius;
        this.hRadiusSquared = this.hRadius * this.hRadius;
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spells = new ArrayList<Subspell>();
        if (this.spellNames == null || this.spellNames.isEmpty()) {
            MagicSpells.error("AreaEffectSpell '" + this.internalName + "' has no spells defined!");
            return;
        }
        for (String spellName : this.spellNames) {
            Subspell spell = new Subspell(spellName);
            if (!spell.process()) {
                MagicSpells.error("AreaEffectSpell '" + this.internalName + "' attempted to use invalid spell '" + spellName + '\'');
                continue;
            }
            if (!(spell.isTargetedLocationSpell() || spell.isTargetedEntityFromLocationSpell() || spell.isTargetedEntitySpell())) {
                MagicSpells.error("AreaEffectSpell '" + this.internalName + "' attempted to use non-targeted spell '" + spellName + '\'');
                continue;
            }
            this.spells.add(spell);
        }
        this.spellNames.clear();
        this.spellNames = null;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Location loc = null;
            if (this.pointBlank) {
                loc = livingEntity.getLocation();
            } else {
                try {
                    Block block = this.getTargetedBlock(livingEntity, power);
                    if (block != null && !BlockUtils.isAir(block.getType())) {
                        loc = block.getLocation().add(0.5, 0.0, 0.5);
                    }
                }
                catch (IllegalStateException block) {
                    // empty catch block
                }
            }
            if (loc == null) {
                return this.noTarget(livingEntity);
            }
            SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, loc, power);
            EventUtil.call(event);
            if (event.isCancelled()) {
                loc = null;
            } else {
                loc = event.getTargetLocation();
                power = event.getPower();
            }
            if (loc == null) {
                return this.noTarget(livingEntity);
            }
            boolean done = this.doAoe(livingEntity, loc, power);
            if (!done && this.failIfNoTargets) {
                return this.noTarget(livingEntity);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.doAoe(caster, target, power);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.doAoe(null, target, power);
    }

    private boolean doAoe(LivingEntity livingEntity, Location location, float basePower) {
        int count = 0;
        Location finalLoc = livingEntity != null ? livingEntity.getLocation() : location;
        location = Util.makeFinite(location);
        ArrayList<LivingEntity> entities = new ArrayList<LivingEntity>();
        for (Entity nearbyEntity : location.getWorld().getNearbyEntities(location, this.hRadius, this.vRadius, this.hRadius)) {
            if (!(nearbyEntity instanceof LivingEntity)) continue;
            entities.add((LivingEntity)nearbyEntity);
        }
        if (this.useProximity) {
            Comparator<LivingEntity> comparator = Comparator.comparingDouble(entity -> entity.getLocation().distanceSquared(finalLoc));
            if (this.reverseProximity) {
                comparator = comparator.reversed();
            }
            entities.sort(comparator);
        }
        for (LivingEntity e : entities) {
            Vector dir;
            double vDistance;
            double hDistance;
            if (this.circleShape && ((hDistance = NumberConversions.square((double)(e.getLocation().getX() - location.getX())) + NumberConversions.square((double)(e.getLocation().getZ() - location.getZ()))) > this.hRadiusSquared || (vDistance = NumberConversions.square((double)(e.getLocation().getY() - location.getY()))) > this.vRadiusSquared) || this.pointBlank && this.cone > 0.0 && FastMath.toDegrees(FastMath.abs((dir = e.getLocation().toVector().subtract(finalLoc.toVector())).angle(finalLoc.getDirection()))) > this.cone) continue;
            LivingEntity target = e;
            float power = basePower;
            if (target.isDead() || livingEntity == null && !this.validTargetList.canTarget((Entity)target) || livingEntity != null && !this.validTargetList.canTarget(livingEntity, (Entity)target)) continue;
            SpellTargetEvent event = new SpellTargetEvent(this, livingEntity, target, power);
            EventUtil.call(event);
            if (event.isCancelled()) continue;
            target = event.getTarget();
            power = event.getPower();
            for (Subspell spell : this.spells) {
                if (this.spellSourceInCenter && spell.isTargetedEntityFromLocationSpell()) {
                    spell.castAtEntityFromLocation(livingEntity, location, target, power);
                    continue;
                }
                if (livingEntity != null && spell.isTargetedEntityFromLocationSpell()) {
                    spell.castAtEntityFromLocation(livingEntity, livingEntity.getLocation(), target, power);
                    continue;
                }
                if (spell.isTargetedEntitySpell()) {
                    spell.castAtEntity(livingEntity, target, power);
                    continue;
                }
                if (!spell.isTargetedLocationSpell()) continue;
                spell.castAtLocation(livingEntity, target.getLocation(), power);
            }
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
            if (this.spellSourceInCenter) {
                this.playSpellEffectsTrail(location, target.getLocation());
            } else if (livingEntity != null) {
                this.playSpellEffectsTrail(livingEntity.getLocation(), target.getLocation());
            }
            if (this.maxTargets <= 0 || ++count < this.maxTargets) continue;
            break;
        }
        if (count > 0 || !this.failIfNoTargets) {
            this.playSpellEffects(EffectPosition.SPECIAL, location);
            if (livingEntity != null) {
                this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
            }
        }
        return count > 0;
    }
}

