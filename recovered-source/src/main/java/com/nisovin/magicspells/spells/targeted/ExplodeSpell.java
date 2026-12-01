/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Animals
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.EntityExplodeEvent
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Random;
import org.bukkit.Bukkit;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Animals;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;

public class ExplodeSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final int explosionSize = this.getConfigInt("explosion-size", 4);
    private final int backfireChance = this.getConfigInt("backfire-chance", 0);
    private final float damageMultiplier = this.getConfigFloat("damage-multiplier", 0.0f);
    private final boolean addFire = this.getConfigBoolean("add-fire", false);
    private final boolean simulateTnt = this.getConfigBoolean("simulate-tnt", true);
    private final boolean ignoreCanceled = this.getConfigBoolean("ignore-cancelled", false);
    private final boolean preventBlockDamage = this.getConfigBoolean("prevent-block-damage", false);
    private final boolean preventPlayerDamage = this.getConfigBoolean("prevent-player-damage", false);
    private final boolean preventAnimalDamage = this.getConfigBoolean("prevent-animal-damage", false);
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor = this.getConfigBoolean("ignore-armor", false);
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;
    private long currentTick = 0L;
    private float currentPower = 0.0f;

    public ExplodeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Block target;
            try {
                target = this.getTargetedBlock(livingEntity, power);
            }
            catch (IllegalStateException e) {
                DebugHandler.debugIllegalState(e);
                target = null;
            }
            if (target != null && !BlockUtils.isAir(target.getType())) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, target.getLocation(), power);
                EventUtil.call(event);
                if (event.isCancelled()) {
                    target = null;
                } else {
                    target = event.getTargetLocation().getBlock();
                    power = event.getPower();
                }
            }
            if (target == null || BlockUtils.isAir(target.getType())) {
                return this.noTarget(livingEntity);
            }
            boolean exploded = this.explode(livingEntity, target.getLocation(), power);
            if (!exploded && !this.ignoreCanceled) {
                return this.noTarget(livingEntity);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private boolean explode(LivingEntity livingEntity, Location target, float power) {
        Random rand;
        boolean cancelled;
        if (this.simulateTnt && (cancelled = MagicSpells.getVolatileCodeHandler().simulateTnt(target, livingEntity, (float)this.explosionSize * power, this.addFire))) {
            return false;
        }
        if (this.backfireChance > 0 && (rand = new Random()).nextInt(10000) < this.backfireChance) {
            target = livingEntity.getLocation();
        }
        this.currentTick = ((World)Bukkit.getWorlds().get(0)).getFullTime();
        this.currentPower = power;
        boolean ret = false;
        ret = MagicSpells.getVolatileCodeHandler().createExplosionByEntity((Entity)livingEntity, target, (float)this.explosionSize * power, this.addFire, !this.preventBlockDamage);
        if (ret) {
            this.playSpellEffects((Entity)livingEntity, target);
        }
        return ret;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.explode(caster, target, power);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (!(this.damageMultiplier > 0.0f) && !this.preventPlayerDamage) {
            return;
        }
        if (event.getCause() != EntityDamageEvent.DamageCause.BLOCK_EXPLOSION && event.getCause() != EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            return;
        }
        if (this.currentTick != ((World)Bukkit.getWorlds().get(0)).getFullTime()) {
            return;
        }
        if (this.preventPlayerDamage && event.getEntity() instanceof Player) {
            event.setCancelled(true);
        } else if (this.preventAnimalDamage && event.getEntity() instanceof Animals) {
            event.setCancelled(true);
        } else if (this.damageMultiplier > 0.0f) {
            event.setDamage((double)Math.round(event.getDamage() * (double)this.damageMultiplier * (double)this.currentPower));
        }
    }

    @EventHandler
    public void onExplode(EntityExplodeEvent event) {
        if (event.isCancelled() || !this.preventBlockDamage) {
            return;
        }
        if (this.currentTick == ((World)Bukkit.getWorlds().get(0)).getFullTime()) {
            event.blockList().clear();
            event.setYield(0.0f);
        }
    }

    private boolean explodespellutil(LivingEntity caster, LivingEntity target, float power) {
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
        this.explodespellutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.explodespellutil(null, target, power);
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
