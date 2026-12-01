/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.ProjectileHitEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.util.projectile.ProjectileManager;
import com.nisovin.magicspells.util.projectile.ProjectileManagers;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.util.Vector;

public class HomingProjectileSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private final HomingProjectileSpell thisSpell = this;
    private NoMagicZoneManager zoneManager;
    private final List<HomingProjectileMonitor> monitors = new ArrayList<HomingProjectileMonitor>();
    private final ProjectileManager projectileManager = ProjectileManagers.getManager(this.getConfigString("projectile-type", "arrow"));
    private final Vector relativeOffset = this.getConfigVector("relative-offset", "0.5,0.5,0");
    private final Vector targetRelativeOffset = this.getConfigVector("target-relative-offset", "0,0.5,0");
    private final int tickInterval = this.getConfigInt("tick-interval", 1);
    private final int airSpellInterval = this.getConfigInt("spell-interval", 20);
    private final int specialEffectInterval = this.getConfigInt("special-effect-interval", 0);
    private int intermediateSpecialEffects = this.getConfigInt("intermediate-special-effect-locations", 0);
    private final float velocity = this.getConfigFloat("velocity", 1.0f);
    private final float hitRadius = this.getConfigFloat("hit-radius", 2.0f);
    private final float verticalHitRadius = this.getConfigFloat("vertical-hit-radius", 2.0f);
    private final boolean stopOnModifierFail = this.getConfigBoolean("stop-on-modifier-fail", true);
    private final double maxDuration = this.getConfigDouble("max-duration", 10.0) * 1000.0;
    private final String hitSpellName = this.getConfigString("spell", "");
    private final String airSpellName = this.getConfigString("spell-on-hit-air", "");
    private final String projectileName = Util.colorize(this.getConfigString("projectile-name", ""));
    private final String groundSpellName = this.getConfigString("spell-on-hit-ground", "");
    private final String modifierSpellName = this.getConfigString("spell-on-modifier-fail", "");
    private final String durationSpellName = this.getConfigString("spell-after-duration", "");
    private Subspell hitSpell;
    private Subspell airSpell;
    private Subspell groundSpell;
    private Subspell modifierSpell;
    private Subspell durationSpell;
    private ModifierSet homingModifiers;
    private List<String> homingModifiersStrings = this.getConfigStringList("homing-modifiers", null);

    public HomingProjectileSpell(MagicConfig config, String spellName) {
        super(config, spellName);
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
        this.zoneManager = MagicSpells.getNoMagicZoneManager();
    }

    @Override
    public void turnOff() {
        for (HomingProjectileMonitor monitor : this.monitors) {
            monitor.stop();
        }
        this.monitors.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            new HomingProjectileMonitor(livingEntity, targetInfo.getTarget(), targetInfo.getPower());
            this.sendMessages(livingEntity, targetInfo.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        new HomingProjectileMonitor(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        new HomingProjectileMonitor(caster, from, target, power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        return false;
    }

    @EventHandler
    public void onProjectileHit(EntityDamageByEntityEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.PROJECTILE) {
            return;
        }
        if (!(event.getEntity() instanceof LivingEntity)) {
            return;
        }
        LivingEntity entity = (LivingEntity)event.getEntity();
        Entity damagerEntity = event.getDamager();
        if (!(damagerEntity instanceof Projectile)) {
            return;
        }
        Projectile projectile = (Projectile)damagerEntity;
        for (HomingProjectileMonitor monitor : this.monitors) {
            if (monitor.projectile == null || !monitor.projectile.equals(projectile) || monitor.target == null || !monitor.target.equals(entity)) continue;
            if (this.hitSpell.isTargetedEntitySpell()) {
                this.hitSpell.castAtEntity(monitor.caster, entity, monitor.power);
            } else if (this.hitSpell.isTargetedLocationSpell()) {
                this.hitSpell.castAtLocation(monitor.caster, entity.getLocation(), monitor.power);
            }
            this.playSpellEffects(EffectPosition.TARGET, (Entity)entity);
            event.setCancelled(true);
            monitor.stop();
            break;
        }
    }

    @EventHandler
    public void onProjectileBlockHit(ProjectileHitEvent e) {
        Projectile projectile = e.getEntity();
        Block block = e.getHitBlock();
        if (block == null) {
            return;
        }
        for (HomingProjectileMonitor monitor : this.monitors) {
            if (monitor.projectile == null || !monitor.projectile.equals(projectile) || monitor.caster == null) continue;
            if (this.groundSpell != null) {
                this.groundSpell.castAtLocation(monitor.caster, projectile.getLocation(), monitor.power);
            }
            monitor.stop();
        }
    }

    private class HomingProjectileMonitor
    implements Runnable {
        private Projectile projectile;
        private Location currentLocation;
        private Location previousLocation;
        private final Location startLocation;
        private LivingEntity caster;
        private LivingEntity target;
        private BoundingBox hitBox;
        private Vector currentVelocity;
        private final float power;
        private long startTime;
        private int taskId;
        private int counter = 0;

        private HomingProjectileMonitor(LivingEntity caster, LivingEntity target, float power) {
            this.caster = caster;
            this.target = target;
            this.power = power;
            this.startLocation = caster.getLocation();
            this.initialize();
        }

        private HomingProjectileMonitor(LivingEntity caster, Location startLocation, LivingEntity target, float power) {
            this.caster = caster;
            this.target = target;
            this.power = power;
            this.startLocation = startLocation;
            this.initialize();
        }

        private void initialize() {
            this.startTime = System.currentTimeMillis();
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, HomingProjectileSpell.this.tickInterval);
            Vector startDir = this.startLocation.clone().getDirection().normalize();
            Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
            this.startLocation.add(horizOffset.multiply(HomingProjectileSpell.this.relativeOffset.getZ())).getBlock().getLocation();
            this.startLocation.add(this.startLocation.getDirection().multiply(HomingProjectileSpell.this.relativeOffset.getX()));
            this.startLocation.setY(this.startLocation.getY() + HomingProjectileSpell.this.relativeOffset.getY());
            this.hitBox = new BoundingBox(this.startLocation, (double)HomingProjectileSpell.this.hitRadius, (double)HomingProjectileSpell.this.verticalHitRadius);
            HomingProjectileSpell.this.playSpellEffects(EffectPosition.CASTER, this.startLocation);
            this.projectile = (Projectile)this.startLocation.getWorld().spawn(this.startLocation, HomingProjectileSpell.this.projectileManager.getProjectileClass());
            this.currentLocation = this.startLocation.clone();
            if (!HomingProjectileSpell.this.projectileName.isEmpty()) {
                this.projectile.setCustomName(HomingProjectileSpell.this.projectileName);
                this.projectile.setCustomNameVisible(true);
            }
            this.currentVelocity = this.target.getLocation().add(0.0, 0.75, 0.0).toVector().subtract(this.projectile.getLocation().toVector()).normalize();
            this.currentVelocity.multiply(HomingProjectileSpell.this.velocity * this.power);
            this.currentVelocity.setY(this.currentVelocity.getY() + 0.15);
            this.projectile.setVelocity(this.currentVelocity);
            HomingProjectileSpell.this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)this.projectile);
            HomingProjectileSpell.this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, this.startLocation, this.projectile.getLocation(), (Entity)this.caster, (Entity)this.projectile);
            HomingProjectileSpell.this.monitors.add(this);
        }

        @Override
        public void run() {
            if (this.caster != null && !this.caster.isValid() || !this.target.isValid()) {
                this.stop();
                return;
            }
            if (this.projectile == null || this.projectile.isDead()) {
                this.stop();
                return;
            }
            if (!this.projectile.getLocation().getWorld().equals(this.target.getWorld())) {
                this.stop();
                return;
            }
            if (HomingProjectileSpell.this.zoneManager.willFizzle(this.currentLocation, (Spell)HomingProjectileSpell.this.thisSpell)) {
                this.stop();
                return;
            }
            if (HomingProjectileSpell.this.homingModifiers != null && !HomingProjectileSpell.this.homingModifiers.check(this.caster)) {
                if (HomingProjectileSpell.this.modifierSpell != null) {
                    HomingProjectileSpell.this.modifierSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                }
                if (HomingProjectileSpell.this.stopOnModifierFail) {
                    this.stop();
                }
                return;
            }
            if (HomingProjectileSpell.this.maxDuration > 0.0 && (double)this.startTime + HomingProjectileSpell.this.maxDuration < (double)System.currentTimeMillis()) {
                if (HomingProjectileSpell.this.durationSpell != null) {
                    HomingProjectileSpell.this.durationSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                }
                this.stop();
                return;
            }
            this.previousLocation = this.projectile.getLocation();
            Vector oldVelocity = new Vector(this.currentVelocity.getX(), this.currentVelocity.getY(), this.currentVelocity.getZ());
            Location targetLoc = this.target.getLocation().clone();
            Vector startDir = targetLoc.clone().getDirection().normalize();
            Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
            targetLoc.add(horizOffset.multiply(HomingProjectileSpell.this.targetRelativeOffset.getZ())).getBlock().getLocation();
            targetLoc.add(targetLoc.getDirection().multiply(HomingProjectileSpell.this.targetRelativeOffset.getX()));
            targetLoc.setY(this.target.getLocation().getY() + HomingProjectileSpell.this.targetRelativeOffset.getY());
            this.currentVelocity = targetLoc.toVector().subtract(this.projectile.getLocation().toVector()).normalize();
            this.currentVelocity.multiply(HomingProjectileSpell.this.velocity * this.power);
            this.currentVelocity.setY(this.currentVelocity.getY() + 0.15);
            this.projectile.setVelocity(this.currentVelocity);
            this.currentLocation = this.projectile.getLocation();
            if (this.counter % HomingProjectileSpell.this.airSpellInterval == 0 && HomingProjectileSpell.this.airSpell != null) {
                HomingProjectileSpell.this.airSpell.castAtLocation(this.caster, this.currentLocation, this.power);
            }
            if (HomingProjectileSpell.this.intermediateSpecialEffects > 0) {
                this.playIntermediateEffectLocations(this.previousLocation, oldVelocity);
            }
            if (HomingProjectileSpell.this.specialEffectInterval > 0 && this.counter % HomingProjectileSpell.this.specialEffectInterval == 0) {
                HomingProjectileSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.currentLocation);
            }
            ++this.counter;
            this.hitBox.setCenter(this.currentLocation);
            if (this.hitBox.contains(targetLoc)) {
                SpellTargetEvent targetEvent = new SpellTargetEvent(HomingProjectileSpell.this.thisSpell, this.caster, this.target, this.power);
                EventUtil.call(targetEvent);
                if (targetEvent.isCancelled()) {
                    return;
                }
                HomingProjectileSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)this.target);
                if (HomingProjectileSpell.this.hitSpell.isTargetedEntitySpell()) {
                    HomingProjectileSpell.this.hitSpell.castAtEntity(this.caster, this.target, this.power);
                } else if (HomingProjectileSpell.this.hitSpell.isTargetedLocationSpell()) {
                    HomingProjectileSpell.this.hitSpell.castAtLocation(this.caster, this.target.getLocation(), this.power);
                }
                this.stop();
            }
        }

        private void playIntermediateEffectLocations(Location old, Vector movement) {
            int divideFactor = HomingProjectileSpell.this.intermediateSpecialEffects + 1;
            movement.setX(movement.getX() / (double)divideFactor);
            movement.setY(movement.getY() / (double)divideFactor);
            movement.setZ(movement.getZ() / (double)divideFactor);
            for (int i = 0; i < HomingProjectileSpell.this.intermediateSpecialEffects; ++i) {
                old = old.add(movement).setDirection(movement);
                HomingProjectileSpell.this.playSpellEffects(EffectPosition.SPECIAL, old);
            }
        }

        private void stop() {
            HomingProjectileSpell.this.playSpellEffects(EffectPosition.DELAYED, this.currentLocation);
            MagicSpells.cancelTask(this.taskId);
            this.caster = null;
            this.target = null;
            this.currentLocation = null;
            if (this.projectile != null) {
                this.projectile.remove();
            }
            this.projectile = null;
        }
    }
}

