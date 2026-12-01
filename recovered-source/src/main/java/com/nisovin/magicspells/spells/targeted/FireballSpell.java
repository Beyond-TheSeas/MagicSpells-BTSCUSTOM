/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Fireball
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.SmallFireball
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.ExplosionPrimeEvent
 *  org.bukkit.projectiles.ProjectileSource
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import org.bukkit.Effect;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.SmallFireball;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public class FireballSpell
extends TargetedSpell
implements TargetedEntityFromLocationSpell {
    private final Map<Fireball, Float> fireballs = new HashMap<Fireball, Float>();
    private final float explosionSize = this.getConfigFloat("explosion-size", 0.0f);
    private final float damageMultiplier = this.getConfigFloat("damage-multiplier", 0.0f);
    private final int taskId;
    private final int noExplosionDamage = this.getConfigInt("no-explosion-damage", 5);
    private final int noExplosionDamageRange = this.getConfigInt("no-explosion-damage-range", 3);
    private final boolean noFire = this.getConfigBoolean("no-fire", true);
    private final boolean noExplosion = this.getConfigBoolean("no-explosion", true);
    private boolean checkPlugins = this.getConfigBoolean("check-plugins", true);
    private final boolean smallFireball = this.getConfigBoolean("small-fireball", false);
    private final boolean fireballGravity = this.getConfigBoolean("gravity", false);
    private final boolean noExplosionEffect = this.getConfigBoolean("no-explosion-effect", true);
    private final boolean requireEntityTarget = this.getConfigBoolean("require-entity-target", false);
    private final boolean doOffsetTargetingCorrections = this.getConfigBoolean("do-offset-targeting-corrections", true);
    private final boolean useRelativeCastLocationOffset = this.getConfigBoolean("use-relative-cast-location-offset", false);
    private final boolean useAbsoluteCastLocationOffset = this.getConfigBoolean("use-absolute-cast-location-offset", false);
    private final Vector relativeCastLocationOffset = this.getConfigVector("relative-cast-position-offset", "0,0,0");
    private final Vector absoluteCastLocationOffset = this.getConfigVector("absolute-cast-position-offset", "0,0,0");
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor = this.getConfigBoolean("ignore-armor", false);
    private final boolean avoidDamageModification;

    public FireballSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.taskId = MagicSpells.scheduleRepeatingTask(() -> this.fireballs.entrySet().removeIf(fireballFloatEntry -> ((Fireball)fireballFloatEntry.getKey()).isDead()), 1200, 1200);
    }

    @Override
    public void turnOff() {
        MagicSpells.cancelTask(this.taskId);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Fireball fireball;
            Location loc;
            Location targetLoc = null;
            boolean selfTarget = false;
            if (this.requireEntityTarget) {
                TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
                if (targetInfo == null) {
                    return this.noTarget(livingEntity);
                }
                LivingEntity entity = targetInfo.getTarget();
                power = targetInfo.getPower();
                if (entity == null) {
                    return this.noTarget(livingEntity);
                }
                if (this.checkPlugins) {
                    MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)livingEntity, (Entity)entity, EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0);
                    EventUtil.call((Event)event);
                    if (event.isCancelled()) {
                        return this.noTarget(livingEntity);
                    }
                }
                targetLoc = entity.getLocation();
                if (entity.equals(livingEntity)) {
                    selfTarget = true;
                }
            }
            Location pLoc = livingEntity.getLocation();
            if (!selfTarget) {
                loc = livingEntity.getEyeLocation().toVector().add(pLoc.getDirection().multiply(2)).toLocation(livingEntity.getWorld(), pLoc.getYaw(), pLoc.getPitch());
                loc = this.offsetLocation(loc);
                loc = this.applyOffsetTargetingCorrection(loc, targetLoc);
            } else {
                loc = pLoc.toVector().add(pLoc.getDirection().setY(0).multiply(2)).toLocation(livingEntity.getWorld(), pLoc.getYaw() + 180.0f, 0.0f);
            }
            if (this.smallFireball && livingEntity instanceof Player) {
                fireball = (Fireball)livingEntity.launchProjectile(SmallFireball.class);
                livingEntity.getWorld().playEffect(livingEntity.getLocation(), Effect.GHAST_SHOOT, 0);
            } else {
                fireball = (Fireball)livingEntity.getWorld().spawn(loc, Fireball.class);
                livingEntity.getWorld().playEffect(livingEntity.getLocation(), Effect.GHAST_SHOOT, 0);
                this.fireballs.put(fireball, Float.valueOf(power));
            }
            fireball.setShooter((ProjectileSource)livingEntity);
            fireball.setGravity(this.fireballGravity);
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
            this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)fireball);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        from = this.offsetLocation(from);
        Vector facing = target.getLocation().toVector().subtract(from.toVector()).normalize();
        Location loc = from.clone();
        Util.setLocationFacingFromVector(loc, facing);
        loc.add(facing.multiply(2));
        Fireball fireball = (Fireball)from.getWorld().spawn(loc, Fireball.class);
        fireball.setGravity(this.fireballGravity);
        if (caster != null) {
            fireball.setShooter((ProjectileSource)caster);
        }
        this.fireballs.put(fireball, Float.valueOf(power));
        if (caster != null) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        } else {
            this.playSpellEffects(EffectPosition.CASTER, from);
        }
        this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)fireball);
        this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, from, fireball.getLocation(), (Entity)caster, (Entity)fireball);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        return this.castAtEntityFromLocation(null, from, target, power);
    }

    private Location offsetLocation(Location loc) {
        Location ret = loc;
        if (this.useRelativeCastLocationOffset) {
            ret = Util.applyRelativeOffset(ret, this.relativeCastLocationOffset);
        }
        if (this.useAbsoluteCastLocationOffset) {
            ret = Util.applyAbsoluteOffset(ret, this.absoluteCastLocationOffset);
        }
        return ret;
    }

    private Location applyOffsetTargetingCorrection(Location origin, Location target) {
        if (this.doOffsetTargetingCorrections && target != null) {
            return Util.faceTarget(origin, target);
        }
        return origin;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onExplosionPrime(ExplosionPrimeEvent event) {
        Entity entityRaw = event.getEntity();
        if (!(entityRaw instanceof Fireball)) {
            return;
        }
        Fireball fireball = (Fireball)entityRaw;
        if (!this.fireballs.containsKey(fireball)) {
            return;
        }
        this.playSpellEffects(EffectPosition.TARGET, fireball.getLocation());
        if (this.noExplosion) {
            event.setCancelled(true);
            Location loc = fireball.getLocation();
            if (this.noExplosionEffect) {
                loc.getWorld().createExplosion(loc, 0.0f);
            }
            if (this.noExplosionDamage > 0) {
                float power = this.fireballs.get(fireball).floatValue();
                List inRange = fireball.getNearbyEntities((double)this.noExplosionDamageRange, (double)this.noExplosionDamageRange, (double)this.noExplosionDamageRange);
                for (Object rawEntity : inRange) {
                    Entity entity = (Entity)rawEntity;
                    if (!(entity instanceof LivingEntity) || !this.validTargetList.canTarget(entity)) continue;
                    LivingEntity damageTarget = (LivingEntity)entity;
                    LivingEntity shooter = (LivingEntity)fireball.getShooter();
                    MagicSpells.runWithMmoItemsDamageBypass(damageTarget, () -> damageTarget.damage((double)Math.round((float)this.noExplosionDamage * power), (Entity)shooter));
                }
            }
            if (!this.noFire) {
                HashSet<Block> fires = new HashSet<Block>();
                for (int x = loc.getBlockX() - 1; x <= loc.getBlockX() + 1; ++x) {
                    for (int y = loc.getBlockY() - 1; y <= loc.getBlockY() + 1; ++y) {
                        for (int z = loc.getBlockZ() - 1; z <= loc.getBlockZ() + 1; ++z) {
                            if (!BlockUtils.isAir(loc.getWorld().getBlockAt(x, y, z).getType())) continue;
                            Block b = loc.getWorld().getBlockAt(x, y, z);
                            BlockUtils.setTypeAndData(b, Material.FIRE, (byte)0, false);
                            fires.add(b);
                        }
                    }
                }
                fireball.remove();
                if (!fires.isEmpty()) {
                    MagicSpells.scheduleDelayedTask(() -> fires.stream().filter(b -> b.getType() == Material.FIRE).forEachOrdered(b -> b.setType(Material.AIR)), 20);
                }
            }
        } else {
            event.setFire(!this.noFire);
            if (this.explosionSize > 0.0f) {
                event.setRadius(this.explosionSize);
            }
        }
        if (this.noExplosion) {
            this.fireballs.remove(fireball);
        } else {
            MagicSpells.scheduleDelayedTask(() -> this.fireballs.remove(fireball), 1);
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onEntityDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        if (!(event instanceof EntityDamageByEntityEvent)) {
            return;
        }
        EntityDamageByEntityEvent evt = (EntityDamageByEntityEvent)event;
        if (event.getCause() != EntityDamageEvent.DamageCause.ENTITY_EXPLOSION && event.getCause() != EntityDamageEvent.DamageCause.PROJECTILE) {
            return;
        }
        Entity damager = evt.getDamager();
        if (!(damager instanceof Fireball) && !(damager instanceof SmallFireball)) {
            return;
        }
        Fireball fireball = (Fireball)damager;
        ProjectileSource shooter = fireball.getShooter();
        if (!(shooter instanceof Player)) {
            return;
        }
        if (!this.fireballs.containsKey(fireball)) {
            return;
        }
        float power = this.fireballs.get(fireball).floatValue();
        if (!this.validTargetList.canTarget((LivingEntity)((Player)shooter), entity)) {
            event.setCancelled(true);
        } else if (this.damageMultiplier > 0.0f) {
            event.setDamage((double)Math.round(event.getDamage() * (double)this.damageMultiplier * (double)power));
        }
    }

    private boolean fireballspellutil(LivingEntity caster, LivingEntity target, float power) {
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
                double damageToApply = dam;
                MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(damageToApply, (Entity)caster));
            } else {
                double damageToApply = dam;
                MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(damageToApply));
            }
        }
        return true;
    }

    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.fireballspellutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.fireballspellutil(null, target, power);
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
}
