/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.spells.instant.ParticleProjectileSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.ProjectileTracker;
import com.nisovin.magicspells.util.SpellFilter;
import java.util.List;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class ProjectileModifySpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final int cone = this.getConfigInt("cone", 0);
    private final int vRadius = this.getConfigInt("vertical-radius", 10);
    private final int hRadius = this.getConfigInt("horizontal-radius", 10);
    private final int maxTargets = this.getConfigInt("max-targets", 0);
    private final boolean pointBlank = this.getConfigBoolean("point-blank", true);
    private final boolean claimProjectiles = this.getConfigBoolean("claim-projectiles", false);
    private final SpellFilter filter;
    private final float velocity;
    private final float acceleration;
    private final int accelerationDelay;
    private final float projectileTurn;
    private final float projectileVertGravity;
    private final float projectileHorizGravity;
    private final int tickInterval;
    private final int spellInterval;
    private final int tickSpellLimit;
    private final int maxEntitiesHit;
    private final int intermediateEffects;
    private final int intermediateHitboxes;
    private final int specialEffectInterval;
    private final float hitRadius;
    private final float verticalHitRadius;
    private final int groundHitRadius;
    private final int groundVerticalHitRadius;
    private final double maxDuration;
    private double maxDistanceSquared;
    private final boolean hugSurface;
    private float heightFromSurface;
    private final boolean controllable;
    private final boolean hitGround;
    private final boolean hitAirAtEnd;
    private final boolean hitAirDuring;
    private final boolean hitAirAfterDuration;
    private final boolean stopOnHitGround;
    private final boolean stopOnModifierFail;
    private Subspell airSpell;
    private Subspell selfSpell;
    private Subspell tickSpell;
    private Subspell entitySpell;
    private Subspell groundSpell;
    private Subspell durationSpell;
    private Subspell modifierSpell;
    private Subspell entityLocationSpell;
    private final String airSpellName;
    private final String selfSpellName;
    private final String tickSpellName;
    private final String entitySpellName;
    private final String groundSpellName;
    private final String durationSpellName;
    private final String modifierSpellName;
    private final String entityLocationSpellName;
    private ModifierSet projModifiers;
    private List<String> projModifiersStrings;

    public ProjectileModifySpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> spellTags = this.getConfigStringList("spell-tags", null);
        List<String> deniedSpellTags = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, spellTags, deniedSpellTags);
        this.velocity = this.getConfigFloat("projectile-velocity", 1.0f);
        this.acceleration = this.getConfigFloat("projectile-acceleration", 0.0f);
        this.accelerationDelay = this.getConfigInt("projectile-acceleration-delay", 0);
        this.projectileTurn = this.getConfigFloat("projectile-turn", 0.0f);
        this.projectileVertGravity = this.getConfigFloat("projectile-vert-gravity", 0.0f);
        this.projectileHorizGravity = this.getConfigFloat("projectile-horiz-gravity", 0.0f);
        this.tickInterval = this.getConfigInt("tick-interval", 2);
        this.spellInterval = this.getConfigInt("spell-interval", 20);
        this.intermediateEffects = this.getConfigInt("intermediate-effects", 0);
        this.specialEffectInterval = this.getConfigInt("special-effect-interval", 1);
        this.maxDistanceSquared = this.getConfigDouble("max-distance", 15.0);
        this.maxDistanceSquared *= this.maxDistanceSquared;
        this.maxDuration = this.getConfigDouble("max-duration", 0.0) * 1000.0;
        this.intermediateHitboxes = this.getConfigInt("intermediate-hitboxes", 0);
        this.tickSpellLimit = this.getConfigInt("tick-spell-limit", 0);
        this.maxEntitiesHit = this.getConfigInt("max-entities-hit", 0);
        this.hitRadius = this.getConfigFloat("hit-radius", 1.5f);
        this.verticalHitRadius = this.getConfigFloat("vertical-hit-radius", this.hitRadius);
        this.groundHitRadius = this.getConfigInt("ground-hit-radius", 1);
        this.groundVerticalHitRadius = this.getConfigInt("ground-vertical-hit-radius", this.groundHitRadius);
        this.hugSurface = this.getConfigBoolean("hug-surface", false);
        if (this.hugSurface) {
            this.heightFromSurface = this.getConfigFloat("height-from-surface", 0.6f);
        }
        this.controllable = this.getConfigBoolean("controllable", false);
        this.hitGround = this.getConfigBoolean("hit-ground", true);
        this.hitAirAtEnd = this.getConfigBoolean("hit-air-at-end", false);
        this.hitAirDuring = this.getConfigBoolean("hit-air-during", false);
        this.hitAirAfterDuration = this.getConfigBoolean("hit-air-after-duration", false);
        this.stopOnHitGround = this.getConfigBoolean("stop-on-hit-ground", true);
        this.stopOnModifierFail = this.getConfigBoolean("stop-on-modifier-fail", true);
        this.airSpellName = this.getConfigString("spell-on-hit-air", "");
        this.selfSpellName = this.getConfigString("spell-on-hit-self", "");
        this.tickSpellName = this.getConfigString("spell-on-tick", "");
        this.groundSpellName = this.getConfigString("spell-on-hit-ground", "");
        this.entitySpellName = this.getConfigString("spell-on-hit-entity", "");
        this.durationSpellName = this.getConfigString("spell-on-duration-end", "");
        this.modifierSpellName = this.getConfigString("spell-on-modifier-fail", "");
        this.entityLocationSpellName = this.getConfigString("spell-on-entity-location", "");
        this.projModifiersStrings = this.getConfigStringList("projectile-modifiers", null);
    }

    @Override
    public void initializeModifiers() {
        super.initializeModifiers();
        if (this.projModifiersStrings != null && !this.projModifiersStrings.isEmpty()) {
            this.projModifiers = new ModifierSet(this.projModifiersStrings);
            this.projModifiersStrings = null;
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.airSpell = new Subspell(this.airSpellName);
        if (!this.airSpell.process() || !this.airSpell.isTargetedLocationSpell()) {
            if (!this.airSpellName.isEmpty()) {
                MagicSpells.error("ProjectileModifySpell '" + this.internalName + "' has an invalid spell-on-hit-air defined!");
            }
            this.airSpell = null;
        }
        this.selfSpell = new Subspell(this.selfSpellName);
        if (!this.selfSpell.process()) {
            if (!this.selfSpellName.isEmpty()) {
                MagicSpells.error("ProjectileModifySpell '" + this.internalName + "' has an invalid spell-on-hit-self defined!");
            }
            this.selfSpell = null;
        }
        this.tickSpell = new Subspell(this.tickSpellName);
        if (!this.tickSpell.process() || !this.tickSpell.isTargetedLocationSpell()) {
            if (!this.tickSpellName.isEmpty()) {
                MagicSpells.error("ProjectileModifySpell '" + this.internalName + "' has an invalid spell-on-tick defined!");
            }
            this.tickSpell = null;
        }
        this.groundSpell = new Subspell(this.groundSpellName);
        if (!this.groundSpell.process() || !this.groundSpell.isTargetedLocationSpell()) {
            if (!this.groundSpellName.isEmpty()) {
                MagicSpells.error("ProjectileModifySpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            }
            this.groundSpell = null;
        }
        this.entitySpell = new Subspell(this.entitySpellName);
        if (!this.entitySpell.process()) {
            if (!this.entitySpellName.isEmpty()) {
                MagicSpells.error("ProjectileModifySpell '" + this.internalName + "' has an invalid spell-on-hit-entity defined!");
            }
            this.entitySpell = null;
        }
        this.durationSpell = new Subspell(this.durationSpellName);
        if (!this.durationSpell.process()) {
            if (!this.durationSpellName.isEmpty()) {
                MagicSpells.error("ProjectileModifySpell '" + this.internalName + "' has an invalid spell-on-duration-end defined!");
            }
            this.durationSpell = null;
        }
        this.modifierSpell = new Subspell(this.modifierSpellName);
        if (!this.modifierSpell.process()) {
            if (!this.modifierSpellName.isEmpty()) {
                MagicSpells.error("ProjectileModifySpell '" + this.internalName + "' has an invalid spell-on-modifier-fail defined!");
            }
            this.modifierSpell = null;
        }
        this.entityLocationSpell = new Subspell(this.entityLocationSpellName);
        if (!this.entityLocationSpell.process() || !this.entityLocationSpell.isTargetedLocationSpell()) {
            if (!this.entityLocationSpellName.isEmpty()) {
                MagicSpells.error("ProjectileModifySpell '" + this.internalName + "' has an invalid spell-on-entity-location defined!");
            }
            this.entityLocationSpell = null;
        }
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
                        loc = block.getLocation();
                    }
                }
                catch (IllegalStateException e) {
                    loc = null;
                }
            }
            if (loc == null) {
                return this.noTarget(livingEntity);
            }
            this.modify(livingEntity, loc);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.modify(caster, target);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.modify(null, target);
    }

    private boolean modify(LivingEntity livingEntity, Location location) {
        int count = 0;
        Vector facing = livingEntity != null ? livingEntity.getLocation().getDirection() : location.getDirection();
        Vector vLoc = livingEntity != null ? livingEntity.getLocation().toVector() : location.toVector();
        BoundingBox box = new BoundingBox(location, (double)this.hRadius, (double)this.vRadius);
        Set<ProjectileTracker> trackerSet = ParticleProjectileSpell.getProjectileTrackers();
        for (ProjectileTracker tracker : trackerSet) {
            Vector dir;
            if (tracker == null || !tracker.getCurrentLocation().getWorld().equals(location.getWorld()) || !box.contains(tracker.getCurrentLocation()) || tracker.getSpell() != null && !this.filter.check(tracker.getSpell()) || this.pointBlank && this.cone > 0 && Math.abs((dir = tracker.getCurrentLocation().toVector().subtract(vLoc)).angle(facing)) > (float)this.cone) continue;
            if (this.claimProjectiles) {
                tracker.setCaster(livingEntity);
            }
            tracker.setAcceleration(this.acceleration);
            tracker.setAccelerationDelay(this.accelerationDelay);
            tracker.setProjectileTurn(this.projectileTurn);
            tracker.setProjectileVertGravity(this.projectileVertGravity);
            tracker.setProjectileHorizGravity(this.projectileHorizGravity);
            tracker.setTickInterval(this.tickInterval);
            tracker.setSpellInterval(this.spellInterval);
            tracker.setIntermediateEffects(this.intermediateEffects);
            tracker.setIntermediateHitboxes(this.intermediateHitboxes);
            tracker.setSpecialEffectInterval(this.specialEffectInterval);
            tracker.setMaxDistanceSquared(this.maxDistanceSquared);
            tracker.setMaxDuration(this.maxDuration);
            tracker.setMaxEntitiesHit(this.maxEntitiesHit);
            tracker.setHorizontalHitRadius(this.hitRadius);
            tracker.setVerticalHitRadius(this.verticalHitRadius);
            tracker.setGroundHorizontalHitRadius(this.groundHitRadius);
            tracker.setGroundVerticalHitRadius(this.groundVerticalHitRadius);
            tracker.setHugSurface(this.hugSurface);
            tracker.setHeightFromSurface(this.heightFromSurface);
            tracker.setControllable(this.controllable);
            tracker.setHitGround(this.hitGround);
            tracker.setHitAirAtEnd(this.hitAirAtEnd);
            tracker.setHitAirDuring(this.hitAirDuring);
            tracker.setHitAirAfterDuration(this.hitAirAfterDuration);
            tracker.setStopOnHitGround(this.stopOnHitGround);
            tracker.setStopOnModifierFail(this.stopOnModifierFail);
            tracker.setProjectileModifiers(this.projModifiers);
            tracker.setTickSpellLimit(this.tickSpellLimit);
            if (this.airSpell != null) {
                tracker.setAirSpell(this.airSpell);
            }
            if (this.tickSpell != null) {
                tracker.setTickSpell(this.tickSpell);
            }
            if (this.selfSpell != null) {
                tracker.setCasterSpell(this.selfSpell);
            }
            if (this.groundSpell != null) {
                tracker.setGroundSpell(this.groundSpell);
            }
            if (this.entitySpell != null) {
                tracker.setEntitySpell(this.entitySpell);
            }
            if (this.durationSpell != null) {
                tracker.setDurationSpell(this.durationSpell);
            }
            if (this.modifierSpell != null) {
                tracker.setModifierSpell(this.modifierSpell);
            }
            if (this.entityLocationSpell != null) {
                tracker.setEntityLocationSpell(this.entityLocationSpell);
            }
            tracker.getCurrentVelocity().multiply(this.velocity);
            this.playSpellEffects(EffectPosition.TARGET, tracker.getCurrentLocation());
            this.playSpellEffectsTrail(location, tracker.getCurrentLocation());
            if (livingEntity != null) {
                this.playSpellEffectsTrail(livingEntity.getLocation(), tracker.getCurrentLocation());
            }
            if (this.maxTargets <= 0 || ++count < this.maxTargets) continue;
            break;
        }
        if (livingEntity != null) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        this.playSpellEffects(EffectPosition.SPECIAL, location);
        return count > 0;
    }
}

