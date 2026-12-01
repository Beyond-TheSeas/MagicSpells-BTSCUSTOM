/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Explosive
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.WitherSkull
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.CreatureSpawnEvent
 *  org.bukkit.event.entity.CreatureSpawnEvent$SpawnReason
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.EntityExplodeEvent
 *  org.bukkit.event.entity.PotionSplashEvent
 *  org.bukkit.event.entity.ProjectileHitEvent
 *  org.bukkit.event.player.PlayerTeleportEvent
 *  org.bukkit.event.player.PlayerTeleportEvent$TeleportCause
 *  org.bukkit.projectiles.ProjectileSource
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.util.projectile.ProjectileManager;
import com.nisovin.magicspells.util.projectile.ProjectileManagers;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Explosive;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.WitherSkull;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.event.entity.PotionSplashEvent;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class ProjectileSpell
extends InstantSpell
implements TargetedLocationSpell {
    private final List<ProjectileMonitor> monitors = new ArrayList<ProjectileMonitor>();
    private NoMagicZoneManager zoneManager;
    private final Random random = new Random();
    private final ProjectileManager projectileManager = ProjectileManagers.getManager(this.getConfigString("projectile-type", "arrow"));
    private final Vector relativeOffset = this.getConfigVector("relative-offset", "0,1.5,0");
    private final int tickInterval = this.getConfigInt("tick-interval", 1);
    private final int tickSpellInterval = this.getConfigInt("spell-interval", 20);
    private final int specialEffectInterval = this.getConfigInt("special-effect-interval", 0);
    private final float rotation = this.getConfigFloat("rotation", 0.0f);
    private final float velocity = this.getConfigFloat("velocity", 1.0f);
    private final float hitRadius = this.getConfigFloat("hit-radius", 2.0f);
    private final float vertSpread = this.getConfigFloat("vertical-spread", 0.0f);
    private final float horizSpread = this.getConfigFloat("horizontal-spread", 0.0f);
    private final float verticalHitRadius = this.getConfigFloat("vertical-hit-radius", 2.0f);
    private final boolean gravity = this.getConfigBoolean("gravity", true);
    private final boolean charged = this.getConfigBoolean("charged", false);
    private final boolean incendiary = this.getConfigBoolean("incendiary", false);
    private final boolean stopOnModifierFail = this.getConfigBoolean("stop-on-modifier-fail", true);
    private final double maxDuration = this.getConfigDouble("max-duration", 10.0) * 1000.0;
    private final String hitSpellName = this.getConfigString("spell", "");
    private final String tickSpellName = this.getConfigString("spell-on-tick", "");
    private final String projectileName = Util.colorize(this.getConfigString("projectile-name", ""));
    private final String groundSpellName = this.getConfigString("spell-on-hit-ground", "");
    private final String modifierSpellName = this.getConfigString("spell-on-modifier-fail", "");
    private final String durationSpellName = this.getConfigString("spell-after-duration", "");
    private Subspell hitSpell;
    private Subspell tickSpell;
    private Subspell groundSpell;
    private Subspell modifierSpell;
    private Subspell durationSpell;
    private ModifierSet projectileModifiers;
    private List<String> projectileModifiersStrings;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor = this.getConfigBoolean("ignore-armor", false);
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public ProjectileSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.projectileModifiersStrings = this.getConfigStringList("projectile-modifiers", null);
    }

    @Override
    public void initializeModifiers() {
        super.initializeModifiers();
        if (this.projectileModifiersStrings != null && !this.projectileModifiersStrings.isEmpty()) {
            this.projectileModifiers = new ModifierSet(this.projectileModifiersStrings);
            this.projectileModifiersStrings = null;
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.hitSpell = new Subspell(this.hitSpellName);
        if (!this.hitSpell.process()) {
            this.hitSpell = null;
            if (!this.hitSpellName.isEmpty()) {
                MagicSpells.error("ProjectileSpell '" + this.internalName + "' has an invalid spell defined!");
            }
        }
        this.groundSpell = new Subspell(this.groundSpellName);
        if (!this.groundSpell.process() || !this.groundSpell.isTargetedLocationSpell()) {
            this.groundSpell = null;
            if (!this.groundSpellName.isEmpty()) {
                MagicSpells.error("ProjectileSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            }
        }
        this.tickSpell = new Subspell(this.tickSpellName);
        if (!this.tickSpell.process() || !this.tickSpell.isTargetedLocationSpell()) {
            this.tickSpell = null;
            if (!this.tickSpellName.isEmpty()) {
                MagicSpells.error("ProjectileSpell '" + this.internalName + "' has an invalid spell-on-tick defined!");
            }
        }
        this.durationSpell = new Subspell(this.durationSpellName);
        if (!this.durationSpell.process() || !this.durationSpell.isTargetedLocationSpell()) {
            this.durationSpell = null;
            if (!this.durationSpellName.isEmpty()) {
                MagicSpells.error("ProjectileSpell '" + this.internalName + "' has an invalid spell-after-duration defined!");
            }
        }
        this.modifierSpell = new Subspell(this.modifierSpellName);
        if (!this.modifierSpell.process() || !this.modifierSpell.isTargetedLocationSpell()) {
            if (!this.modifierSpellName.isEmpty()) {
                MagicSpells.error("ProjectileSpell '" + this.internalName + "' has an invalid spell-on-modifier-fail defined!");
            }
            this.modifierSpell = null;
        }
        this.zoneManager = MagicSpells.getNoMagicZoneManager();
    }

    @Override
    public void turnOff() {
        for (ProjectileMonitor monitor : this.monitors) {
            monitor.stop();
        }
        this.monitors.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            new ProjectileMonitor(livingEntity, livingEntity.getLocation(), power);
            return Spell.PostCastAction.HANDLE_NORMALLY;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        new ProjectileMonitor(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof WitherSkull)) {
            return;
        }
        Projectile projectile = (Projectile)entity;
        for (ProjectileMonitor monitor : this.monitors) {
            if (monitor.projectile == null || !monitor.projectile.equals(projectile)) continue;
            event.setCancelled(true);
            monitor.stop();
            break;
        }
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
        for (ProjectileMonitor monitor : this.monitors) {
            if (monitor.projectile == null || !monitor.projectile.equals(projectile)) continue;
            if (this.hitSpell != null && this.hitSpell.isTargetedEntitySpell()) {
                this.hitSpell.castAtEntity(monitor.caster, entity, monitor.power);
            } else if (this.hitSpell != null && this.hitSpell.isTargetedLocationSpell()) {
                this.hitSpell.castAtLocation(monitor.caster, entity.getLocation(), monitor.power);
            }
            this.playSpellEffects(EffectPosition.TARGET, (Entity)entity);
            event.setCancelled(true);
            event.setDamage(0.0);
            monitor.stop();
            break;
        }
    }

    @EventHandler(ignoreCancelled=true)
    public void onEnderTeleport(PlayerTeleportEvent event) {
        if (event.getCause() != PlayerTeleportEvent.TeleportCause.ENDER_PEARL) {
            return;
        }
        for (ProjectileMonitor monitor : this.monitors) {
            if (event.getTo() == null || monitor.projectile == null || !this.locationsEqual(monitor.projectile.getLocation(), event.getTo())) continue;
            event.setCancelled(true);
            return;
        }
    }

    @EventHandler(ignoreCancelled=true)
    public void onPotionSplash(PotionSplashEvent event) {
        for (ProjectileMonitor monitor : this.monitors) {
            if (monitor.projectile == null || !monitor.projectile.equals(event.getPotion())) continue;
            event.setCancelled(true);
            return;
        }
    }

    @EventHandler(ignoreCancelled=true)
    public void onCreatureSpawn(CreatureSpawnEvent event) {
        if (event.getSpawnReason() != CreatureSpawnEvent.SpawnReason.EGG) {
            return;
        }
        for (ProjectileMonitor monitor : this.monitors) {
            if (monitor.projectile == null || !this.locationsEqual(monitor.projectile.getLocation(), event.getLocation())) continue;
            event.setCancelled(true);
            return;
        }
    }

    @EventHandler
    public void onProjectileBlockHit(ProjectileHitEvent e) {
        Projectile projectile = e.getEntity();
        Block block = e.getHitBlock();
        if (block == null) {
            return;
        }
        for (ProjectileMonitor monitor : this.monitors) {
            if (monitor.projectile == null || !monitor.projectile.equals(projectile)) continue;
            if (monitor.caster != null && this.groundSpell != null) {
                this.groundSpell.castAtLocation(monitor.caster, projectile.getLocation(), monitor.power);
            }
            monitor.stop();
        }
    }

    private boolean locationsEqual(Location loc1, Location loc2) {
        return Math.abs(loc1.getX() - loc2.getX()) < 0.1 && Math.abs(loc1.getY() - loc2.getY()) < 0.1 && Math.abs(loc1.getZ() - loc2.getZ()) < 0.1;
    }

    private boolean projectileutil(LivingEntity caster, LivingEntity target, float power) {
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

    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.projectileutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.projectileutil(null, target, power);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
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

    private class ProjectileMonitor
    implements Runnable {
        private Projectile projectile;
        private Location currentLocation;
        private final Location startLocation;
        private LivingEntity caster;
        private Vector currentVelocity;
        private final float power;
        private long startTime;
        private int taskId;
        private int counter = 0;

        private ProjectileMonitor(LivingEntity caster, Location startLocation, float power) {
            this.caster = caster;
            this.power = power;
            this.startLocation = startLocation;
            this.initialize();
        }

        private void initialize() {
            this.startTime = System.currentTimeMillis();
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, ProjectileSpell.this.tickInterval);
            Vector startDir = this.startLocation.clone().getDirection().normalize();
            Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
            this.startLocation.add(horizOffset.multiply(ProjectileSpell.this.relativeOffset.getZ())).getBlock().getLocation();
            this.startLocation.add(this.startLocation.getDirection().multiply(ProjectileSpell.this.relativeOffset.getX()));
            this.startLocation.setY(this.startLocation.getY() + ProjectileSpell.this.relativeOffset.getY());
            this.currentLocation = this.startLocation.clone();
            ProjectileSpell.this.playSpellEffects(EffectPosition.CASTER, this.startLocation);
            this.projectile = (Projectile)this.startLocation.getWorld().spawn(this.startLocation, ProjectileSpell.this.projectileManager.getProjectileClass());
            this.currentVelocity = this.startLocation.getDirection();
            this.currentVelocity.multiply(ProjectileSpell.this.velocity * this.power);
            if (ProjectileSpell.this.rotation != 0.0f) {
                Util.rotateVector(this.currentVelocity, ProjectileSpell.this.rotation);
            }
            if (ProjectileSpell.this.horizSpread > 0.0f || ProjectileSpell.this.vertSpread > 0.0f) {
                float rx = -1.0f + ProjectileSpell.this.random.nextFloat() * 2.0f;
                float ry = -1.0f + ProjectileSpell.this.random.nextFloat() * 2.0f;
                float rz = -1.0f + ProjectileSpell.this.random.nextFloat() * 2.0f;
                this.currentVelocity.add(new Vector(rx * ProjectileSpell.this.horizSpread, ry * ProjectileSpell.this.vertSpread, rz * ProjectileSpell.this.horizSpread));
            }
            this.projectile.setVelocity(this.currentVelocity);
            this.projectile.setGravity(ProjectileSpell.this.gravity);
            this.projectile.setShooter((ProjectileSource)this.caster);
            if (!ProjectileSpell.this.projectileName.isEmpty()) {
                this.projectile.setCustomName(ProjectileSpell.this.projectileName);
                this.projectile.setCustomNameVisible(true);
            }
            if (this.projectile instanceof WitherSkull) {
                ((WitherSkull)this.projectile).setCharged(ProjectileSpell.this.charged);
            }
            if (this.projectile instanceof Explosive) {
                ((Explosive)this.projectile).setIsIncendiary(ProjectileSpell.this.incendiary);
            }
            ProjectileSpell.this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)this.projectile);
            ProjectileSpell.this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, this.startLocation, this.projectile.getLocation(), (Entity)this.caster, (Entity)this.projectile);
            ProjectileSpell.this.monitors.add(this);
        }

        @Override
        public void run() {
            if (this.caster != null && !this.caster.isValid()) {
                this.stop();
                return;
            }
            if (this.projectile == null || this.projectile.isDead()) {
                this.stop();
                return;
            }
            if (ProjectileSpell.this.zoneManager.willFizzle(this.currentLocation, (Spell)ProjectileSpell.this)) {
                this.stop();
                return;
            }
            if (ProjectileSpell.this.projectileModifiers != null && this.caster instanceof Player && !ProjectileSpell.this.projectileModifiers.check(this.caster)) {
                if (ProjectileSpell.this.modifierSpell != null) {
                    ProjectileSpell.this.modifierSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                }
                if (ProjectileSpell.this.stopOnModifierFail) {
                    this.stop();
                }
                return;
            }
            if (ProjectileSpell.this.maxDuration > 0.0 && (double)this.startTime + ProjectileSpell.this.maxDuration < (double)System.currentTimeMillis()) {
                if (ProjectileSpell.this.durationSpell != null) {
                    ProjectileSpell.this.durationSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                }
                this.stop();
                return;
            }
            this.currentLocation = this.projectile.getLocation();
            this.currentLocation.setDirection(this.projectile.getVelocity());
            if (this.counter % ProjectileSpell.this.tickSpellInterval == 0 && ProjectileSpell.this.tickSpell != null) {
                ProjectileSpell.this.tickSpell.castAtLocation(this.caster, this.currentLocation, this.power);
            }
            if (ProjectileSpell.this.specialEffectInterval > 0 && this.counter % ProjectileSpell.this.specialEffectInterval == 0) {
                ProjectileSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.currentLocation);
            }
            ++this.counter;
            for (Entity e : this.projectile.getNearbyEntities((double)ProjectileSpell.this.hitRadius, (double)ProjectileSpell.this.verticalHitRadius, (double)ProjectileSpell.this.hitRadius)) {
                if (!(e instanceof LivingEntity) || !ProjectileSpell.this.validTargetList.canTarget(this.caster, e)) continue;
                SpellTargetEvent event = new SpellTargetEvent(ProjectileSpell.this, this.caster, (LivingEntity)e, this.power);
                EventUtil.call(event);
                if (event.isCancelled()) continue;
                if (ProjectileSpell.this.hitSpell != null) {
                    ProjectileSpell.this.hitSpell.castAtEntity(this.caster, (LivingEntity)e, event.getPower());
                }
                this.stop();
                return;
            }
        }

        private void stop() {
            ProjectileSpell.this.playSpellEffects(EffectPosition.DELAYED, this.currentLocation);
            MagicSpells.cancelTask(this.taskId);
            this.caster = null;
            this.currentLocation = null;
            if (this.projectile != null) {
                this.projectile.remove();
            }
            this.projectile = null;
        }
    }
}
