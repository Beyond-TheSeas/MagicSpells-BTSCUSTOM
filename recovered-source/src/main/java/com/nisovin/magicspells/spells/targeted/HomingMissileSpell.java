/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellPreImpactEvent;
import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.ValidTargetChecker;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import io.papermc.lib.PaperLib;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Set;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class HomingMissileSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private final HomingMissileSpell thisSpell = this;
    private NoMagicZoneManager zoneManager;
    private ModifierSet homingModifiers;
    private List<String> homingModifiersStrings = this.getConfigStringList("homing-modifiers", null);
    private final Vector effectOffset = this.getConfigVector("effect-offset", "0,0,0");
    private final Vector relativeOffset = this.getConfigVector("relative-offset", "0,0.6,0");
    private final Vector targetRelativeOffset = this.getConfigVector("target-relative-offset", "0,0.6,0");
    private final boolean hitGround = this.getConfigBoolean("hit-ground", false);
    private boolean hitAirDuring = this.getConfigBoolean("hit-air-during", false);
    private final boolean stopOnHitGround = this.getConfigBoolean("stop-on-hit-ground", false);
    private final boolean stopOnModifierFail = this.getConfigBoolean("stop-on-modifier-fail", true);
    private final boolean hitAirAfterDuration = this.getConfigBoolean("hit-air-after-duration", false);
    private final String hitSpellName = this.getConfigString("spell", "");
    private final String airSpellName = this.getConfigString("spell-on-hit-air", "");
    private final String groundSpellName = this.getConfigString("spell-on-hit-ground", "");
    private final String modifierSpellName = this.getConfigString("spell-on-modifier-fail", "");
    private final String durationSpellName = this.getConfigString("spell-after-duration", "");
    private final String entityLocationSpellName = this.getConfigString("spell-on-entity-location", "");
    private Subspell hitSpell;
    private Subspell airSpell;
    private Subspell groundSpell;
    private Subspell modifierSpell;
    private Subspell durationSpell;
    private Subspell entityLocationSpell;
    private final double maxDuration = this.getConfigDouble("max-duration", 20.0) * 1000.0;
    private final float yOffset = this.getConfigFloat("y-offset", 0.6f);
    private final float hitRadius = this.getConfigFloat("hit-radius", 1.5f);
    private final float ticksPerSecond;
    private final float velocityPerTick;
    private final float verticalHitRadius = this.getConfigFloat("vertical-hit-radius", this.hitRadius);
    private final float projectileInertia = this.getConfigFloat("projectile-inertia", 1.5f);
    private final float projectileVelocity = this.getConfigFloat("projectile-velocity", 5.0f);
    private final int tickInterval = this.getConfigInt("tick-interval", 2);
    private final int airSpellInterval = this.getConfigInt("spell-interval", 20);
    private final int specialEffectInterval = this.getConfigInt("special-effect-interval", 2);
    private int intermediateSpecialEffects = this.getConfigInt("intermediate-special-effect-locations", 0);
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public HomingMissileSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.ticksPerSecond = 20.0f / (float)this.tickInterval;
        this.velocityPerTick = this.projectileVelocity / this.ticksPerSecond;
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        if (this.airSpellInterval <= 0) {
            this.hitAirDuring = false;
        }
        if (this.yOffset != 0.6f) {
            this.relativeOffset.setY(this.yOffset);
        }
        if (this.intermediateSpecialEffects < 0) {
            this.intermediateSpecialEffects = 0;
        }
    }

    @Override
    public void initializeModifiers() {
        super.initializeModifiers();
        if (this.homingModifiersStrings != null && !this.homingModifiersStrings.isEmpty()) {
            this.homingModifiers = new ModifierSet(this.homingModifiersStrings);
            this.homingModifiersStrings = null;
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.hitSpell = new Subspell(this.hitSpellName);
        if (!this.hitSpell.process()) {
            this.hitSpell = null;
            if (!this.hitSpellName.isEmpty()) {
                MagicSpells.error("HomingMissileSpell '" + this.internalName + "' has an invalid spell defined!");
            }
        }
        this.groundSpell = new Subspell(this.groundSpellName);
        if (!this.groundSpell.process() || !this.groundSpell.isTargetedLocationSpell()) {
            this.groundSpell = null;
            if (!this.groundSpellName.isEmpty()) {
                MagicSpells.error("HomingMissileSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            }
        }
        this.airSpell = new Subspell(this.airSpellName);
        if (!this.airSpell.process() || !this.airSpell.isTargetedLocationSpell()) {
            this.airSpell = null;
            if (!this.airSpellName.isEmpty()) {
                MagicSpells.error("HomingMissileSpell '" + this.internalName + "' has an invalid spell-on-hit-air defined!");
            }
        }
        this.durationSpell = new Subspell(this.durationSpellName);
        if (!this.durationSpell.process() || !this.durationSpell.isTargetedLocationSpell()) {
            this.durationSpell = null;
            if (!this.durationSpellName.isEmpty()) {
                MagicSpells.error("HomingMissileSpell '" + this.internalName + "' has an invalid spell-after-duration defined!");
            }
        }
        this.modifierSpell = new Subspell(this.modifierSpellName);
        if (!this.modifierSpell.process() || !this.modifierSpell.isTargetedLocationSpell()) {
            if (!this.modifierSpellName.isEmpty()) {
                MagicSpells.error("HomingMissileSpell '" + this.internalName + "' has an invalid spell-on-modifier-fail defined!");
            }
            this.modifierSpell = null;
        }
        this.entityLocationSpell = new Subspell(this.entityLocationSpellName);
        if (!this.entityLocationSpell.process() || !this.entityLocationSpell.isTargetedLocationSpell()) {
            if (!this.entityLocationSpellName.isEmpty()) {
                MagicSpells.error("HomingMissileSpell '" + this.internalName + "' has an invalid spell-on-entity-location defined!");
            }
            this.entityLocationSpell = null;
        }
        this.zoneManager = MagicSpells.getNoMagicZoneManager();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            ValidTargetChecker checker = this.hitSpell != null ? this.hitSpell.getSpell().getValidTargetChecker() : null;
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power, checker);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            new MissileTracker(livingEntity, target.getTarget(), target.getPower());
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        new MissileTracker(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        new MissileTracker(null, target, power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        new MissileTracker(caster, from, target, power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        new MissileTracker(null, from, target, power);
        return true;
    }

    private boolean homingmissileutil(LivingEntity caster, LivingEntity target, float power) {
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

    private class MissileTracker
    implements Runnable {
        Set<Effect> effectSet;
        Set<Entity> entitySet;
        Set<ArmorStand> armorStandSet;
        LivingEntity caster;
        LivingEntity target;
        Location currentLocation;
        Vector currentVelocity;
        BoundingBox hitBox;
        float power;
        long startTime;
        int taskId;
        int counter = 0;

        private MissileTracker(LivingEntity caster, LivingEntity target, float power) {
            this.currentLocation = caster.getLocation().clone();
            this.currentVelocity = this.currentLocation.getDirection();
            this.init(caster, target, power);
            HomingMissileSpell.this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        }

        private MissileTracker(LivingEntity caster, Location startLocation, LivingEntity target, float power) {
            this.currentLocation = startLocation.clone();
            if (Float.isNaN(this.currentLocation.getPitch())) {
                this.currentLocation.setPitch(0.0f);
            }
            this.currentVelocity = target.getLocation().clone().toVector().subtract(this.currentLocation.toVector()).normalize();
            this.init(caster, target, power);
            if (caster != null) {
                HomingMissileSpell.this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
            } else {
                HomingMissileSpell.this.playSpellEffects(EffectPosition.CASTER, startLocation);
            }
        }

        private void init(LivingEntity caster, LivingEntity target, float power) {
            this.caster = caster;
            this.target = target;
            this.power = power;
            this.currentVelocity.multiply(HomingMissileSpell.this.velocityPerTick);
            this.startTime = System.currentTimeMillis();
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, HomingMissileSpell.this.tickInterval);
            Vector startDir = caster.getLocation().clone().getDirection().normalize();
            Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
            this.currentLocation.add(horizOffset.multiply(HomingMissileSpell.this.relativeOffset.getZ())).getBlock().getLocation();
            this.currentLocation.add(this.currentLocation.getDirection().multiply(HomingMissileSpell.this.relativeOffset.getX()));
            this.currentLocation.setY(this.currentLocation.getY() + HomingMissileSpell.this.relativeOffset.getY());
            this.hitBox = new BoundingBox(this.currentLocation, (double)HomingMissileSpell.this.hitRadius, (double)HomingMissileSpell.this.verticalHitRadius);
            this.effectSet = HomingMissileSpell.this.playSpellEffectLibEffects(EffectPosition.PROJECTILE, this.currentLocation);
            this.entitySet = HomingMissileSpell.this.playSpellEntityEffects(EffectPosition.PROJECTILE, this.currentLocation);
            this.armorStandSet = caster instanceof Player ? HomingMissileSpell.this.playSpellArmorStandEffects(EffectPosition.PROJECTILE, this.currentLocation, (Player)caster) : HomingMissileSpell.this.playSpellArmorStandEffects(EffectPosition.PROJECTILE, this.currentLocation, null);
        }

        @Override
        public void run() {
            if (this.caster != null && !this.caster.isValid() || !this.target.isValid()) {
                this.stop();
                return;
            }
            if (!this.currentLocation.getWorld().equals(this.target.getWorld())) {
                this.stop();
                return;
            }
            if (HomingMissileSpell.this.zoneManager.willFizzle(this.currentLocation, (Spell)HomingMissileSpell.this.thisSpell)) {
                this.stop();
                return;
            }
            if (HomingMissileSpell.this.homingModifiers != null && !HomingMissileSpell.this.homingModifiers.check(this.caster)) {
                if (HomingMissileSpell.this.modifierSpell != null) {
                    HomingMissileSpell.this.modifierSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                }
                if (HomingMissileSpell.this.stopOnModifierFail) {
                    this.stop();
                }
                return;
            }
            if (HomingMissileSpell.this.maxDuration > 0.0 && (double)this.startTime + HomingMissileSpell.this.maxDuration < (double)System.currentTimeMillis()) {
                if (HomingMissileSpell.this.hitAirAfterDuration && HomingMissileSpell.this.durationSpell != null) {
                    HomingMissileSpell.this.durationSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                }
                this.stop();
                return;
            }
            Location oldLocation = this.currentLocation.clone();
            Location targetLoc = this.target.getLocation().clone();
            Vector startDir = targetLoc.clone().getDirection().normalize();
            Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
            targetLoc.add(horizOffset.multiply(HomingMissileSpell.this.targetRelativeOffset.getZ())).getBlock().getLocation();
            targetLoc.add(targetLoc.getDirection().multiply(HomingMissileSpell.this.targetRelativeOffset.getX()));
            targetLoc.setY(this.target.getLocation().getY() + HomingMissileSpell.this.targetRelativeOffset.getY());
            this.currentLocation.add(this.currentVelocity);
            Vector oldVelocity = new Vector(this.currentVelocity.getX(), this.currentVelocity.getY(), this.currentVelocity.getZ());
            this.currentVelocity.multiply(HomingMissileSpell.this.projectileInertia);
            this.currentVelocity.add(targetLoc.clone().subtract(this.currentLocation).toVector().normalize());
            this.currentVelocity.normalize().multiply(HomingMissileSpell.this.velocityPerTick);
            if (this.armorStandSet != null || this.entitySet != null) {
                Vector dir = this.currentLocation.getDirection().normalize();
                Vector offset = new Vector(-dir.getZ(), 0.0, dir.getX()).normalize();
                Location effectLoc = this.currentLocation.clone();
                effectLoc.add(offset.multiply(HomingMissileSpell.this.effectOffset.getZ())).getBlock().getLocation();
                effectLoc.add(effectLoc.getDirection().multiply(HomingMissileSpell.this.effectOffset.getX()));
                effectLoc.setY(effectLoc.getY() + HomingMissileSpell.this.effectOffset.getY());
                if (this.armorStandSet != null) {
                    for (ArmorStand armorStand : this.armorStandSet) {
                        PaperLib.teleportAsync((Entity)armorStand, effectLoc);
                    }
                }
                if (this.entitySet != null) {
                    for (Entity entity : this.entitySet) {
                        PaperLib.teleportAsync(entity, effectLoc);
                    }
                }
            }
            if (HomingMissileSpell.this.stopOnHitGround && !BlockUtils.isPathable(this.currentLocation.getBlock())) {
                if (HomingMissileSpell.this.hitGround && HomingMissileSpell.this.groundSpell != null) {
                    HomingMissileSpell.this.groundSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                }
                this.stop();
                return;
            }
            if (HomingMissileSpell.this.hitAirDuring && this.counter % HomingMissileSpell.this.airSpellInterval == 0 && HomingMissileSpell.this.airSpell != null) {
                HomingMissileSpell.this.airSpell.castAtLocation(this.caster, this.currentLocation, this.power);
            }
            if (HomingMissileSpell.this.intermediateSpecialEffects > 0) {
                this.playIntermediateEffectLocations(oldLocation, oldVelocity);
            }
            this.currentLocation.setDirection(this.currentVelocity);
            this.playMissileEffect(this.currentLocation);
            if (this.effectSet != null) {
                for (Effect effect : this.effectSet) {
                    effect.setLocation(this.currentLocation);
                }
            }
            if (HomingMissileSpell.this.specialEffectInterval > 0 && this.counter % HomingMissileSpell.this.specialEffectInterval == 0) {
                HomingMissileSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.currentLocation);
            }
            ++this.counter;
            if (HomingMissileSpell.this.hitSpell == null) {
                return;
            }
            this.hitBox.setCenter(this.currentLocation);
            if (this.hitBox.contains(targetLoc)) {
                SpellPreImpactEvent preImpact = new SpellPreImpactEvent(HomingMissileSpell.this.hitSpell.getSpell(), HomingMissileSpell.this.thisSpell, this.caster, this.target, this.power);
                EventUtil.call(preImpact);
                if (!preImpact.getRedirected()) {
                    if (HomingMissileSpell.this.hitSpell.isTargetedEntitySpell()) {
                        HomingMissileSpell.this.hitSpell.castAtEntity(this.caster, this.target, this.power);
                    } else if (HomingMissileSpell.this.hitSpell.isTargetedLocationSpell()) {
                        HomingMissileSpell.this.hitSpell.castAtLocation(this.caster, this.target.getLocation(), this.power);
                    }
                    if (HomingMissileSpell.this.entityLocationSpell != null) {
                        HomingMissileSpell.this.entityLocationSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                    }
                    HomingMissileSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)this.target);
                    this.stop();
                } else {
                    this.redirect();
                    this.power = preImpact.getPower();
                }
            }
        }

        private void playIntermediateEffectLocations(Location old, Vector movement) {
            int divideFactor = HomingMissileSpell.this.intermediateSpecialEffects + 1;
            movement.setX(movement.getX() / (double)divideFactor);
            movement.setY(movement.getY() / (double)divideFactor);
            movement.setZ(movement.getZ() / (double)divideFactor);
            for (int i = 0; i < HomingMissileSpell.this.intermediateSpecialEffects; ++i) {
                old = old.add(movement).setDirection(movement);
                this.playMissileEffect(old);
            }
        }

        private void playMissileEffect(Location loc) {
            HomingMissileSpell.this.playSpellEffects(EffectPosition.SPECIAL, loc);
        }

        private void redirect() {
            LivingEntity temp = this.target;
            this.target = this.caster;
            this.caster = temp;
            this.currentVelocity.multiply(-1.0f);
        }

        private void stop() {
            HomingMissileSpell.this.playSpellEffects(EffectPosition.DELAYED, this.currentLocation);
            MagicSpells.cancelTask(this.taskId);
            if (this.effectSet != null) {
                for (Effect effect : this.effectSet) {
                    effect.cancel();
                }
            }
            if (this.armorStandSet != null) {
                for (ArmorStand armorStand : this.armorStandSet) {
                    armorStand.remove();
                }
            }
            if (this.entitySet != null) {
                for (Entity entity : this.entitySet) {
                    entity.remove();
                }
            }
            this.caster = null;
            this.target = null;
            this.currentLocation = null;
            this.currentVelocity = null;
        }
    }
}
