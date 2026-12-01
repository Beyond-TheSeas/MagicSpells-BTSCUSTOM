/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.ProjectileTracker;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetList;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class ParticleProjectileSpell
extends InstantSpell
implements TargetedLocationSpell,
TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private static Set<ProjectileTracker> trackerSet;
    private final float targetYOffset;
    private float startXOffset;
    private float startYOffset;
    private float startZOffset;
    private final Vector relativeOffset;
    private final Vector effectOffset;
    private final float acceleration;
    private final int accelerationDelay;
    private final float projectileTurn;
    private final float projectileVelocity;
    private final float projectileVertOffset;
    private final float projectileHorizOffset;
    private final double verticalRotation;
    private final double horizontalRotation;
    private final float projectileVertSpread;
    private final float projectileHorizSpread;
    private final float projectileVertGravity;
    private final float projectileHorizGravity;
    private final int tickInterval;
    private final float ticksPerSecond;
    private final int spellInterval;
    private final int intermediateEffects;
    private final int specialEffectInterval;
    private final int tickSpellLimit;
    private final int intermediateHitboxes;
    private int maxEntitiesHit;
    private final float hitRadius;
    private final float verticalHitRadius;
    private final int groundHitRadius;
    private final int groundVerticalHitRadius;
    private final Set<Material> groundMaterials;
    private final Set<Material> disallowedGroundMaterials;
    private final double maxDuration;
    private double maxDistanceSquared;
    private final boolean hugSurface;
    private float heightFromSurface;
    private final boolean controllable;
    private final boolean changePitch;
    private final boolean hitSelf;
    private final boolean hitGround;
    private final boolean hitPlayers;
    private final boolean hitAirAtEnd;
    private final boolean hitAirDuring;
    private final boolean hitNonPlayers;
    private final boolean hitAirAfterDuration;
    private final boolean stopOnHitEntity;
    private final boolean stopOnHitGround;
    private final boolean stopOnModifierFail;
    private final boolean allowCasterInteract;
    private final boolean powerAffectsVelocity;
    private ModifierSet projModifiers;
    private List<String> projModifiersStrings;
    private final List<String> interactions;
    private final Map<String, Subspell> interactionSpells;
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
    private Subspell defaultSpell;
    private final String defaultSpellName;
    private LivingEntity caster;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public ParticleProjectileSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        trackerSet = new HashSet<ProjectileTracker>();
        float startForwardOffset = this.getConfigFloat("start-forward-offset", 1.0f);
        this.startXOffset = this.getConfigFloat("start-x-offset", 1.0f);
        if (startForwardOffset != 1.0f) {
            this.startXOffset = startForwardOffset;
        }
        this.startYOffset = this.getConfigFloat("start-y-offset", 1.0f);
        this.startZOffset = this.getConfigFloat("start-z-offset", 0.0f);
        this.targetYOffset = this.getConfigFloat("target-y-offset", 0.0f);
        this.relativeOffset = this.getConfigVector("relative-offset", "1,1,0");
        if (this.relativeOffset.getX() != 1.0) {
            this.startXOffset = (float)this.relativeOffset.getX();
        }
        if (this.relativeOffset.getY() != 1.0) {
            this.startYOffset = (float)this.relativeOffset.getY();
        }
        if (this.relativeOffset.getZ() != 0.0) {
            this.startZOffset = (float)this.relativeOffset.getZ();
        }
        this.effectOffset = this.getConfigVector("effect-offset", "0,0,0");
        this.acceleration = this.getConfigFloat("projectile-acceleration", 0.0f);
        this.accelerationDelay = this.getConfigInt("projectile-acceleration-delay", 0);
        this.projectileTurn = this.getConfigFloat("projectile-turn", 0.0f);
        this.projectileVelocity = this.getConfigFloat("projectile-velocity", 10.0f);
        this.projectileVertOffset = this.getConfigFloat("projectile-vert-offset", 0.0f);
        this.projectileHorizOffset = this.getConfigFloat("projectile-horiz-offset", 0.0f);
        this.verticalRotation = this.getConfigDouble("vertical-rotation", 0.0);
        this.horizontalRotation = this.getConfigDouble("horizontal-rotation", 0.0);
        float projectileGravity = this.getConfigFloat("projectile-gravity", 0.0f);
        this.projectileVertGravity = this.getConfigFloat("projectile-vert-gravity", projectileGravity);
        this.projectileHorizGravity = this.getConfigFloat("projectile-horiz-gravity", 0.0f);
        float projectileSpread = this.getConfigFloat("projectile-spread", 0.0f);
        this.projectileVertSpread = this.getConfigFloat("projectile-vertical-spread", projectileSpread);
        this.projectileHorizSpread = this.getConfigFloat("projectile-horizontal-spread", projectileSpread);
        this.tickInterval = this.getConfigInt("tick-interval", 2);
        this.ticksPerSecond = 20.0f / (float)this.tickInterval;
        this.spellInterval = this.getConfigInt("spell-interval", 20);
        this.intermediateEffects = this.getConfigInt("intermediate-effects", 0);
        this.specialEffectInterval = this.getConfigInt("special-effect-interval", 1);
        this.maxDistanceSquared = this.getConfigDouble("max-distance", 15.0);
        this.maxDistanceSquared *= this.maxDistanceSquared;
        this.maxDuration = this.getConfigDouble("max-duration", 0.0) * 1000.0;
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.tickSpellLimit = this.getConfigInt("tick-spell-limit", 0);
        this.intermediateHitboxes = this.getConfigInt("intermediate-hitboxes", 0);
        this.maxEntitiesHit = this.getConfigInt("max-entities-hit", 0);
        this.hitRadius = this.getConfigFloat("hit-radius", 1.5f);
        this.verticalHitRadius = this.getConfigFloat("vertical-hit-radius", this.hitRadius);
        this.groundHitRadius = this.getConfigInt("ground-hit-radius", 0);
        this.groundVerticalHitRadius = this.getConfigInt("ground-vertical-hit-radius", this.groundHitRadius);
        this.groundMaterials = new HashSet<Material>();
        List<String> groundMaterialNames = this.getConfigStringList("ground-materials", null);
        if (groundMaterialNames != null) {
            for (String str : groundMaterialNames) {
                Material material = Util.getMaterial(str);
                if (material == null || !material.isBlock()) continue;
                this.groundMaterials.add(material);
            }
        } else {
            for (Material material : Material.values()) {
                if (BlockUtils.isPathable(material)) continue;
                this.groundMaterials.add(material);
            }
        }
        this.disallowedGroundMaterials = new HashSet<Material>();
        List<String> disallowedGroundMaterialNames = this.getConfigStringList("disallowed-ground-materials", null);
        if (disallowedGroundMaterialNames != null) {
            for (String str : disallowedGroundMaterialNames) {
                Material material = Util.getMaterial(str);
                if (material == null || !material.isBlock()) continue;
                this.disallowedGroundMaterials.add(material);
            }
        }
        this.hugSurface = this.getConfigBoolean("hug-surface", false);
        if (this.hugSurface) {
            this.heightFromSurface = this.getConfigFloat("height-from-surface", 0.6f);
        }
        this.controllable = this.getConfigBoolean("controllable", false);
        this.changePitch = this.getConfigBoolean("change-pitch", true);
        this.hitSelf = this.getConfigBoolean("hit-self", false);
        this.hitGround = this.getConfigBoolean("hit-ground", true);
        this.hitPlayers = this.getConfigBoolean("hit-players", false);
        this.hitAirAtEnd = this.getConfigBoolean("hit-air-at-end", false);
        this.hitAirDuring = this.getConfigBoolean("hit-air-during", false);
        this.hitNonPlayers = this.getConfigBoolean("hit-non-players", true);
        this.hitAirAfterDuration = this.getConfigBoolean("hit-air-after-duration", false);
        this.stopOnHitGround = this.getConfigBoolean("stop-on-hit-ground", true);
        this.stopOnHitEntity = this.getConfigBoolean("stop-on-hit-entity", true);
        this.stopOnModifierFail = this.getConfigBoolean("stop-on-modifier-fail", true);
        this.allowCasterInteract = this.getConfigBoolean("allow-caster-interact", true);
        this.powerAffectsVelocity = this.getConfigBoolean("power-affects-velocity", true);
        if (this.stopOnHitEntity) {
            this.maxEntitiesHit = 1;
        }
        this.validTargetList.enforce(ValidTargetList.TargetingElement.TARGET_SELF, this.hitSelf);
        this.validTargetList.enforce(ValidTargetList.TargetingElement.TARGET_PLAYERS, this.hitPlayers);
        this.validTargetList.enforce(ValidTargetList.TargetingElement.TARGET_NONPLAYERS, this.hitNonPlayers);
        this.projModifiersStrings = this.getConfigStringList("projectile-modifiers", null);
        this.interactions = this.getConfigStringList("interactions", null);
        this.interactionSpells = new HashMap<String, Subspell>();
        this.defaultSpellName = this.getConfigString("spell", "");
        this.airSpellName = this.getConfigString("spell-on-hit-air", this.defaultSpellName);
        this.selfSpellName = this.getConfigString("spell-on-hit-self", this.defaultSpellName);
        this.tickSpellName = this.getConfigString("spell-on-tick", this.defaultSpellName);
        this.groundSpellName = this.getConfigString("spell-on-hit-ground", this.defaultSpellName);
        this.entitySpellName = this.getConfigString("spell-on-hit-entity", this.defaultSpellName);
        this.durationSpellName = this.getConfigString("spell-on-duration-end", this.defaultSpellName);
        this.modifierSpellName = this.getConfigString("spell-on-modifier-fail", this.defaultSpellName);
        this.entityLocationSpellName = this.getConfigString("spell-on-entity-location", "");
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
        this.defaultSpell = new Subspell(this.defaultSpellName);
        if (!this.defaultSpell.process()) {
            if (!this.defaultSpellName.isEmpty()) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell defined!");
            }
            this.defaultSpell = null;
        }
        this.airSpell = new Subspell(this.airSpellName);
        if (!this.airSpell.process() || !this.airSpell.isTargetedLocationSpell()) {
            if (!this.airSpellName.equals(this.defaultSpellName)) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell-on-hit-air defined!");
            }
            this.airSpell = null;
        }
        this.selfSpell = new Subspell(this.selfSpellName);
        if (!this.selfSpell.process()) {
            if (!this.selfSpellName.equals(this.defaultSpellName)) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell-on-hit-self defined!");
            }
            this.selfSpell = null;
        }
        this.tickSpell = new Subspell(this.tickSpellName);
        if (!this.tickSpell.process() || !this.tickSpell.isTargetedLocationSpell()) {
            if (!this.tickSpellName.equals(this.defaultSpellName)) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell-on-tick defined!");
            }
            this.tickSpell = null;
        }
        this.groundSpell = new Subspell(this.groundSpellName);
        if (!this.groundSpell.process() || !this.groundSpell.isTargetedLocationSpell()) {
            if (!this.groundSpellName.equals(this.defaultSpellName)) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            }
            this.groundSpell = null;
        }
        this.entitySpell = new Subspell(this.entitySpellName);
        if (!this.entitySpell.process()) {
            if (!this.entitySpellName.equals(this.defaultSpellName)) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell-on-hit-entity defined!");
            }
            this.entitySpell = null;
        }
        this.durationSpell = new Subspell(this.durationSpellName);
        if (!this.durationSpell.process()) {
            if (!this.durationSpellName.equals(this.defaultSpellName)) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell-on-duration-end defined!");
            }
            this.durationSpell = null;
        }
        this.modifierSpell = new Subspell(this.modifierSpellName);
        if (!this.modifierSpell.process()) {
            if (!this.modifierSpellName.equals(this.defaultSpellName)) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell-on-modifier-fail defined!");
            }
            this.modifierSpell = null;
        }
        this.entityLocationSpell = new Subspell(this.entityLocationSpellName);
        if (!this.entityLocationSpell.process() || !this.entityLocationSpell.isTargetedLocationSpell()) {
            if (!this.entityLocationSpellName.isEmpty()) {
                MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an invalid spell-on-entity-location defined!");
            }
            this.entityLocationSpell = null;
        }
        if (this.interactions != null && !this.interactions.isEmpty()) {
            for (String str : this.interactions) {
                String[] params = str.split(" ");
                if (params[0] == null) continue;
                Subspell projectile = new Subspell(params[0]);
                if (!projectile.process() || !(projectile.getSpell() instanceof ParticleProjectileSpell)) {
                    MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an interaction with '" + params[0] + "' but that's not a valid particle projectile!");
                    continue;
                }
                if (params.length == 1) {
                    this.interactionSpells.put(params[0], null);
                    continue;
                }
                if (params.length <= 1 || params[1] == null) continue;
                Subspell collisionSpell = new Subspell(params[1]);
                if (!collisionSpell.process() || !collisionSpell.isTargetedLocationSpell()) {
                    MagicSpells.error("ParticleProjectileSpell '" + this.internalName + "' has an interaction with '" + params[0] + "' and their spell on collision '" + params[1] + "' is not a valid spell!");
                    continue;
                }
                this.interactionSpells.put(params[0], collisionSpell);
            }
        }
    }

    @Override
    public void turnOff() {
        for (ProjectileTracker tracker : trackerSet) {
            tracker.stop(false);
        }
        trackerSet.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            ProjectileTracker tracker = new ProjectileTracker(caster, power);
            this.setupProjectile(tracker);
            tracker.start(caster.getLocation());
            this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.caster = caster;
        ProjectileTracker tracker = new ProjectileTracker(caster, power);
        this.setupProjectile(tracker);
        tracker.start(target);
        this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        Location targetLoc = target.clone();
        if (Float.isNaN(targetLoc.getPitch())) {
            targetLoc.setPitch(0.0f);
        }
        ProjectileTracker tracker = new ProjectileTracker(null, power);
        this.setupProjectile(tracker);
        tracker.start(target);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        if (!caster.getLocation().getWorld().equals(target.getLocation().getWorld())) {
            return false;
        }
        this.caster = caster;
        Location targetLoc = from.clone();
        if (Float.isNaN(targetLoc.getPitch())) {
            targetLoc.setPitch(0.0f);
        }
        ProjectileTracker tracker = new ProjectileTracker(caster, power);
        this.setupProjectile(tracker);
        tracker.startTarget(from, target);
        this.playSpellEffects(from, (Entity)target);
        return true;
    }

    private boolean particleprojectileutil(LivingEntity caster, LivingEntity target, float power) {
        double dam = this.calcDamage((Player)caster, this.damage, power);
        if (caster != null && this.checkPlugins && dam > 0.0) {
            MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, dam);
            EventUtil.call((Event)event);
            if (event.isCancelled()) {
                return false;
            }
            if (!this.avoidDamageModification) {
                dam = event.getDamage();
            }
        }
        if (dam > 0.0) {
            if (this.ignoreArmor) {
                double health = target.getHealth() - dam;
                if (health < 0.0) {
                    health = 0.0;
                }
                target.setHealth(health);
                target.playEffect(EntityEffect.HURT);
            } else if (caster != null) {
                target.damage(dam, (Entity)caster);
            } else {
                target.damage(dam);
            }
        }
        return true;
    }

    private double calcDamage(Player caster, double damage, float power) {
        if (this.eqDamage == null) {
            return damage * (double)power;
        }
        Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, this.eqDamage));
        BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
        return result.doubleValue() * (double)power;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        if (!from.getWorld().equals(target.getLocation().getWorld())) {
            return false;
        }
        Location targetLoc = from.clone();
        if (Float.isNaN(targetLoc.getPitch())) {
            targetLoc.setPitch(0.0f);
        }
        ProjectileTracker tracker = new ProjectileTracker(null, power);
        this.setupProjectile(tracker);
        tracker.startTarget(from, target);
        this.playSpellEffects(from, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!caster.getLocation().getWorld().equals(target.getLocation().getWorld())) {
            return false;
        }
        this.caster = caster;
        ProjectileTracker tracker = new ProjectileTracker(caster, power);
        this.setupProjectile(tracker);
        tracker.startTarget(caster.getLocation(), target);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    public static Set<ProjectileTracker> getProjectileTrackers() {
        return trackerSet;
    }

    public void playEffects(EffectPosition position, Location loc) {
        this.playSpellEffects(position, loc);
    }

    public void playEffects(EffectPosition position, Entity entity) {
        this.playSpellEffects(position, entity);
    }

    public Set<Effect> playEffectsProjectile(EffectPosition position, Location location) {
        return this.playSpellEffectLibEffects(position, location);
    }

    public Set<Entity> playEntityEffectsProjectile(EffectPosition position, Location location) {
        return this.playSpellEntityEffects(position, location);
    }

    public Set<ArmorStand> playArmorStandEffectsProjectile(EffectPosition position, Location location, LivingEntity caster) {
        this.caster = caster;
        return this.caster instanceof Player ? this.playSpellArmorStandEffects(position, location, (Player)this.caster) : this.playSpellArmorStandEffects(position, location, null);
    }

    private void setupProjectile(ProjectileTracker tracker) {
        tracker.setSpell(this);
        tracker.setStartXOffset(this.startXOffset);
        tracker.setStartYOffset(this.startYOffset);
        tracker.setStartZOffset(this.startZOffset);
        tracker.setTargetYOffset(this.targetYOffset);
        tracker.setEffectOffset(this.effectOffset);
        tracker.setAcceleration(this.acceleration);
        tracker.setAccelerationDelay(this.accelerationDelay);
        tracker.setProjectileTurn(this.projectileTurn);
        tracker.setProjectileVelocity(this.projectileVelocity);
        tracker.setProjectileVertOffset(this.projectileVertOffset);
        tracker.setProjectileHorizOffset(this.projectileHorizOffset);
        tracker.setVerticalRotation(this.verticalRotation);
        tracker.setHorizontalRotation(this.horizontalRotation);
        tracker.setProjectileVertGravity(this.projectileVertGravity);
        tracker.setProjectileHorizGravity(this.projectileHorizGravity);
        tracker.setProjectileVertSpread(this.projectileVertSpread);
        tracker.setProjectileHorizSpread(this.projectileHorizSpread);
        tracker.setTickInterval(this.tickInterval);
        tracker.setTicksPerSecond(this.ticksPerSecond);
        tracker.setSpellInterval(this.spellInterval);
        tracker.setIntermediateEffects(this.intermediateEffects);
        tracker.setIntermediateHitboxes(this.intermediateHitboxes);
        tracker.setSpecialEffectInterval(this.specialEffectInterval);
        tracker.setMaxDistanceSquared(this.maxDistanceSquared);
        tracker.setMaxDuration(this.maxDuration);
        tracker.setTickSpellLimit(this.tickSpellLimit);
        tracker.setMaxEntitiesHit(this.maxEntitiesHit);
        tracker.setHorizontalHitRadius(this.hitRadius);
        tracker.setVerticalHitRadius(this.verticalHitRadius);
        tracker.setGroundHorizontalHitRadius(this.groundHitRadius);
        tracker.setGroundVerticalHitRadius(this.groundVerticalHitRadius);
        tracker.setGroundMaterials(this.groundMaterials);
        tracker.setDisallowedGroundMaterials(this.disallowedGroundMaterials);
        tracker.setHugSurface(this.hugSurface);
        tracker.setHeightFromSurface(this.heightFromSurface);
        tracker.setControllable(this.controllable);
        tracker.setChangePitch(this.changePitch);
        tracker.setHitGround(this.hitGround);
        tracker.setHitAirAtEnd(this.hitAirAtEnd);
        tracker.setHitAirDuring(this.hitAirDuring);
        tracker.setHitAirAfterDuration(this.hitAirAfterDuration);
        tracker.setStopOnHitGround(this.stopOnHitGround);
        tracker.setStopOnModifierFail(this.stopOnModifierFail);
        tracker.setAllowCasterInteract(this.allowCasterInteract);
        tracker.setPowerAffectsVelocity(this.powerAffectsVelocity);
        tracker.setTargetList(this.validTargetList);
        tracker.setProjectileModifiers(this.projModifiers);
        tracker.setInteractionSpells(this.interactionSpells);
        tracker.setAirSpell(this.airSpell);
        tracker.setTickSpell(this.tickSpell);
        tracker.setCasterSpell(this.selfSpell);
        tracker.setGroundSpell(this.groundSpell);
        tracker.setEntitySpell(this.entitySpell);
        tracker.setDurationSpell(this.durationSpell);
        tracker.setModifierSpell(this.modifierSpell);
        tracker.setEntityLocationSpell(this.entityLocationSpell);
    }
}
