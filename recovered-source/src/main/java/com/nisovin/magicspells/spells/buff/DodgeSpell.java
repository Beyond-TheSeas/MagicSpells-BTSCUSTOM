/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.ParticleProjectileHitEvent;
import com.nisovin.magicspells.shaded.effectlib.util.RandomUtils;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.ProjectileTracker;
import com.nisovin.magicspells.util.SpellFilter;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.util.Vector;

public class DodgeSpell
extends BuffSpell {
    private final Set<UUID> entities = new HashSet<UUID>();
    private final float distance = this.getConfigFloat("distance", 2.0f);
    private final SpellFilter filter;
    private Subspell spellBeforeDodge;
    private Subspell spellAfterDodge;
    private final String spellBeforeDodgeName = this.getConfigString("spell-before-dodge", "");
    private final String spellAfterDodgeName = this.getConfigString("spell-after-dodge", "");

    public DodgeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> spellTags = this.getConfigStringList("spell-tags", null);
        List<String> deniedSpellTags = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, spellTags, deniedSpellTags);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellBeforeDodge = new Subspell(this.spellBeforeDodgeName);
        if (!this.spellBeforeDodge.process() || !this.spellBeforeDodge.isTargetedLocationSpell()) {
            if (!this.spellBeforeDodgeName.isEmpty()) {
                MagicSpells.error("DodgeSpell '" + this.internalName + "' has an invalid spell-before-dodge defined!");
            }
            this.spellBeforeDodge = null;
        }
        this.spellAfterDodge = new Subspell(this.spellAfterDodgeName);
        if (!this.spellAfterDodge.process() || !this.spellAfterDodge.isTargetedLocationSpell()) {
            if (!this.spellAfterDodgeName.isEmpty()) {
                MagicSpells.error("DodgeSpell '" + this.internalName + "' has an invalid spell-after-dodge defined!");
            }
            this.spellAfterDodge = null;
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.entities.add(entity.getUniqueId());
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.entities.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.entities.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        for (EffectPosition pos : EffectPosition.values()) {
            this.cancelEffectForAllPlayers(pos);
        }
        this.entities.clear();
    }

    @EventHandler
    public void onProjectileHit(ParticleProjectileHitEvent e) {
        LivingEntity target = e.getTarget();
        if (!this.isActive(target)) {
            return;
        }
        Spell spell = e.getSpell();
        if (spell != null && !this.filter.check(spell)) {
            return;
        }
        ProjectileTracker tracker = e.getTracker();
        if (tracker == null) {
            return;
        }
        if (tracker.getCaster().equals(target)) {
            return;
        }
        e.setCancelled(true);
        tracker.getImmune().add(target);
        this.dodge(target, tracker.getCurrentLocation());
        this.playSpellEffects(EffectPosition.TARGET, tracker.getCurrentLocation());
    }

    private void dodge(LivingEntity entity, Location location) {
        Location targetLoc = location.clone();
        Location entityLoc = entity.getLocation().clone();
        this.playSpellEffects(EffectPosition.SPECIAL, entityLoc);
        Vector v = RandomUtils.getRandomCircleVector().multiply(this.distance);
        targetLoc.add(v);
        targetLoc.setDirection(entity.getLocation().getDirection());
        if (this.spellBeforeDodge != null) {
            this.spellBeforeDodge.castAtLocation(entity, entityLoc, 1.0f);
        }
        if (!BlockUtils.isPathable(targetLoc.getBlock().getType()) || !BlockUtils.isPathable(targetLoc.getBlock().getRelative(BlockFace.UP))) {
            return;
        }
        entity.teleport(targetLoc);
        this.addUseAndChargeCost(entity);
        this.playSpellEffectsTrail(entityLoc, targetLoc);
        this.playSpellEffects(EffectPosition.DELAYED, targetLoc);
        if (this.spellAfterDodge != null) {
            this.spellAfterDodge.castAtLocation(entity, targetLoc, 1.0f);
        }
    }
}

