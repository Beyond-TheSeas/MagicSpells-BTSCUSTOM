/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetList;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import io.papermc.lib.PaperLib;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class OrbitSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedLocationSpell {
    private static Set<OrbitTracker> trackerSet;
    private final ValidTargetList entityTargetList;
    private final List<String> targetList;
    private final double maxDuration;
    private final int tickInterval;
    private final int vertExpandDelay;
    private final int horizExpandDelay;
    private final float yOffset;
    private final float hitRadius;
    private final float orbitRadius;
    private final float horizOffset;
    private final float ticksPerSecond;
    private final float distancePerTick;
    private final float vertExpandRadius;
    private final float verticalHitRadius;
    private final float horizExpandRadius;
    private final float secondsPerRevolution;
    private final boolean stopOnHitEntity;
    private final boolean stopOnHitGround;
    private final boolean counterClockwise;
    private final boolean requireEntityTarget;
    private final String orbitSpellName;
    private final String groundSpellName;
    private final String entitySpellName;
    private Subspell orbitSpell;
    private Subspell groundSpell;
    private Subspell entitySpell;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public OrbitSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        trackerSet = new HashSet<OrbitTracker>();
        this.targetList = this.getConfigStringList("can-hit", null);
        this.entityTargetList = new ValidTargetList((Spell)this, this.targetList, null);
        this.maxDuration = this.getConfigDouble("max-duration", 20.0) * 1000.0;
        this.tickInterval = this.getConfigInt("tick-interval", 2);
        this.vertExpandDelay = this.getConfigInt("vert-expand-delay", 0);
        this.horizExpandDelay = this.getConfigInt("horiz-expand-delay", 0);
        this.yOffset = this.getConfigFloat("y-offset", 0.6f);
        this.hitRadius = this.getConfigFloat("hit-radius", 1.0f);
        this.orbitRadius = this.getConfigFloat("orbit-radius", 1.0f);
        this.horizOffset = this.getConfigFloat("start-horiz-offset", 0.0f);
        this.vertExpandRadius = this.getConfigFloat("vert-expand-radius", 0.0f);
        this.verticalHitRadius = this.getConfigFloat("vertical-hit-radius", 1.0f);
        this.horizExpandRadius = this.getConfigFloat("horiz-expand-radius", 0.0f);
        this.secondsPerRevolution = this.getConfigFloat("seconds-per-revolution", 3.0f);
        this.stopOnHitEntity = this.getConfigBoolean("stop-on-hit-entity", false);
        this.stopOnHitGround = this.getConfigBoolean("stop-on-hit-ground", false);
        this.counterClockwise = this.getConfigBoolean("counter-clockwise", false);
        this.requireEntityTarget = this.getConfigBoolean("require-entity-target", true);
        this.orbitSpellName = this.getConfigString("spell", "");
        this.groundSpellName = this.getConfigString("spell-on-hit-ground", "");
        this.entitySpellName = this.getConfigString("spell-on-hit-entity", "");
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.ticksPerSecond = 20.0f / (float)this.tickInterval;
        this.distancePerTick = 6.28f / (this.ticksPerSecond * this.secondsPerRevolution);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.orbitSpell = new Subspell(this.orbitSpellName);
        if (!this.orbitSpell.process() || !this.orbitSpell.isTargetedLocationSpell()) {
            this.orbitSpell = null;
            if (!this.orbitSpellName.isEmpty()) {
                MagicSpells.error("OrbitSpell '" + this.internalName + "' has an invalid spell defined!");
            }
        }
        this.groundSpell = new Subspell(this.groundSpellName);
        if (!this.groundSpell.process() || !this.groundSpell.isTargetedLocationSpell()) {
            this.groundSpell = null;
            if (!this.groundSpellName.isEmpty()) {
                MagicSpells.error("OrbitSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            }
        }
        this.entitySpell = new Subspell(this.entitySpellName);
        if (!this.entitySpell.process() || !this.entitySpell.isTargetedEntitySpell()) {
            this.entitySpell = null;
            if (!this.entitySpellName.isEmpty()) {
                MagicSpells.error("OrbitSpell '" + this.internalName + "' has an invalid spell-on-hit-entity defined!");
            }
        }
    }

    @Override
    public void turnOff() {
        for (OrbitTracker tracker : trackerSet) {
            tracker.stop(false);
        }
        trackerSet.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            if (this.requireEntityTarget) {
                TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
                if (target == null) {
                    return this.noTarget(livingEntity);
                }
                new OrbitTracker(livingEntity, target.getTarget(), target.getPower());
                this.playSpellEffects((Entity)livingEntity, (Entity)target.getTarget());
                this.sendMessages(livingEntity, target.getTarget(), args2);
                return Spell.PostCastAction.NO_MESSAGES;
            }
            Block block = this.getTargetedBlock(livingEntity, power);
            if (block != null) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, block.getLocation(), power);
                EventUtil.call(event);
                if (event.isCancelled()) {
                    block = null;
                } else {
                    block = event.getTargetLocation().getBlock();
                    power = event.getPower();
                }
            }
            if (block == null) {
                return this.noTarget(livingEntity);
            }
            new OrbitTracker(livingEntity, block.getLocation().add(0.5, 0.0, 0.5), power);
            return Spell.PostCastAction.HANDLE_NORMALLY;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        new OrbitTracker(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        new OrbitTracker(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    public boolean hasOrbit(LivingEntity target) {
        for (OrbitTracker orbitTracker : trackerSet) {
            if (orbitTracker.target == null || !orbitTracker.target.equals(target)) continue;
            return true;
        }
        return false;
    }

    public void removeOrbits(LivingEntity target) {
        HashSet<OrbitTracker> toRemove = new HashSet<OrbitTracker>();
        for (OrbitTracker tracker2 : trackerSet) {
            if (tracker2.target == null || !tracker2.target.equals(target) || !this.internalName.equals(tracker2.internalName)) continue;
            tracker2.stop(false);
            toRemove.add(tracker2);
        }
        toRemove.forEach(tracker -> trackerSet.remove(tracker));
        toRemove.clear();
    }

    private boolean orbitutil(LivingEntity caster, LivingEntity target, float power) {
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

    private class OrbitTracker
    implements Runnable {
        private String internalName;
        private Set<Entity> entitySet;
        private Set<ArmorStand> armorStandSet;
        private LivingEntity caster;
        private LivingEntity target;
        private Location targetLoc;
        private Vector currentPosition;
        private BoundingBox box;
        private Set<LivingEntity> immune;
        private final float power;
        private float orbRadius;
        private float orbHeight;
        private int taskId;
        private int repeatingHorizTaskId;
        private int repeatingVertTaskId;
        private long startTime;

        private OrbitTracker(LivingEntity caster, LivingEntity target, float power) {
            this.caster = caster;
            this.target = target;
            this.power = power;
            this.targetLoc = target.getLocation();
            this.initialize();
        }

        private OrbitTracker(LivingEntity caster, Location targetLoc, float power) {
            this.caster = caster;
            this.targetLoc = targetLoc;
            this.power = power;
            this.initialize();
        }

        private void initialize() {
            this.internalName = OrbitSpell.this.internalName;
            this.startTime = System.currentTimeMillis();
            this.currentPosition = this.targetLoc.getDirection().setY(0);
            Util.rotateVector(this.currentPosition, OrbitSpell.this.horizOffset);
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, OrbitSpell.this.tickInterval);
            this.orbRadius = OrbitSpell.this.orbitRadius;
            this.orbHeight = OrbitSpell.this.yOffset;
            this.immune = new HashSet<LivingEntity>();
            this.box = new BoundingBox(this.targetLoc, (double)OrbitSpell.this.hitRadius, (double)OrbitSpell.this.verticalHitRadius);
            if (OrbitSpell.this.horizExpandDelay > 0) {
                this.repeatingHorizTaskId = MagicSpells.scheduleRepeatingTask(() -> this.orbRadius += OrbitSpell.this.horizExpandRadius, OrbitSpell.this.horizExpandDelay, OrbitSpell.this.horizExpandDelay);
            }
            if (OrbitSpell.this.vertExpandDelay > 0) {
                this.repeatingVertTaskId = MagicSpells.scheduleRepeatingTask(() -> this.orbHeight += OrbitSpell.this.vertExpandRadius, OrbitSpell.this.vertExpandDelay, OrbitSpell.this.vertExpandDelay);
            }
            this.entitySet = OrbitSpell.this.playSpellEntityEffects(EffectPosition.PROJECTILE, this.targetLoc);
            this.armorStandSet = this.caster instanceof Player ? OrbitSpell.this.playSpellArmorStandEffects(EffectPosition.PROJECTILE, this.targetLoc, (Player)this.caster) : OrbitSpell.this.playSpellArmorStandEffects(EffectPosition.PROJECTILE, this.targetLoc, null);
            trackerSet.add(this);
        }

        @Override
        public void run() {
            Location loc;
            if (!this.caster.isValid() || this.target != null && !this.target.isValid()) {
                this.stop(true);
                return;
            }
            if (OrbitSpell.this.maxDuration > 0.0 && (double)this.startTime + OrbitSpell.this.maxDuration < (double)System.currentTimeMillis()) {
                this.stop(true);
                return;
            }
            if (this.target != null) {
                this.targetLoc = this.target.getLocation();
            }
            if (OrbitSpell.this.isTransparent((loc = this.getLocation()).getBlock())) {
                if (OrbitSpell.this.groundSpell != null) {
                    OrbitSpell.this.groundSpell.castAtLocation(this.caster, loc, this.power);
                }
                if (OrbitSpell.this.stopOnHitGround) {
                    this.stop(true);
                    return;
                }
            }
            OrbitSpell.this.playSpellEffects(EffectPosition.SPECIAL, loc);
            if (this.armorStandSet != null) {
                for (ArmorStand armorStand : this.armorStandSet) {
                    PaperLib.teleportAsync((Entity)armorStand, loc);
                }
            }
            if (this.entitySet != null) {
                for (Entity entity : this.entitySet) {
                    if (entity != null) {
                        PaperLib.teleportAsync(entity, loc);
                    }
                }
            }
            if (OrbitSpell.this.orbitSpell != null) {
                OrbitSpell.this.orbitSpell.castAtLocation(this.caster, loc, this.power);
            }
            this.box.setCenter(loc);
            for (LivingEntity e : this.caster.getWorld().getLivingEntities()) {
                if (e.equals(this.caster) || e.isDead() || this.immune.contains(e) || !this.box.contains((Entity)e) || OrbitSpell.this.entityTargetList != null && !OrbitSpell.this.entityTargetList.canTarget((Entity)e)) continue;
                SpellTargetEvent event = new SpellTargetEvent(OrbitSpell.this, this.caster, e, this.power);
                EventUtil.call(event);
                if (event.isCancelled()) continue;
                this.immune.add(event.getTarget());
                if (OrbitSpell.this.entitySpell != null) {
                    OrbitSpell.this.entitySpell.castAtEntity(event.getCaster(), event.getTarget(), event.getPower());
                }
                OrbitSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)event.getTarget());
                OrbitSpell.this.playSpellEffectsTrail(this.targetLoc, event.getTarget().getLocation());
                if (!OrbitSpell.this.stopOnHitEntity) continue;
                this.stop(true);
                return;
            }
        }

        private Location getLocation() {
            Vector perp = OrbitSpell.this.counterClockwise ? new Vector(this.currentPosition.getZ(), 0.0, -this.currentPosition.getX()) : new Vector(-this.currentPosition.getZ(), 0.0, this.currentPosition.getX());
            this.currentPosition.add(perp.multiply(OrbitSpell.this.distancePerTick)).normalize();
            return this.targetLoc.clone().add(0.0, (double)this.orbHeight, 0.0).add(this.currentPosition.clone().multiply(this.orbRadius)).setDirection(perp);
        }

        private void stop(boolean removeTracker) {
            if (this.target != null && this.target.isValid()) {
                OrbitSpell.this.playSpellEffects(EffectPosition.DELAYED, this.getLocation());
            }
            MagicSpells.cancelTask(this.taskId);
            MagicSpells.cancelTask(this.repeatingHorizTaskId);
            MagicSpells.cancelTask(this.repeatingVertTaskId);
            if (this.armorStandSet != null) {
                for (ArmorStand armorStand : this.armorStandSet) {
                    if (armorStand != null) {
                        armorStand.remove();
                    }
                }
            }
            if (this.entitySet != null) {
                for (Entity entity : this.entitySet) {
                    if (entity != null) {
                        entity.remove();
                    }
                }
            }
            this.caster = null;
            this.target = null;
            this.targetLoc = null;
            this.currentPosition = null;
            if (removeTracker) {
                trackerSet.remove(this);
            }
        }
    }
}
