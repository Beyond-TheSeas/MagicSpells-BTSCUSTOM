/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.block.Block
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
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class ForcebombSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final float force = this.getConfigFloat("pushback-force", 30.0f) / 10.0f;
    private final float yForce = this.getConfigFloat("additional-vertical-force", 15.0f) / 10.0f;
    private final float yOffset = this.getConfigFloat("y-offset", 0.0f);
    private final float maxYForce = this.getConfigFloat("max-vertical-force", 20.0f) / 10.0f;
    private double radiusSquared = this.getConfigDouble("radius", 3.0);
    private final boolean callTargetEvents;
    private final boolean addVelocityInstead;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public ForcebombSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.radiusSquared > (double)MagicSpells.getGlobalRadius()) {
            this.radiusSquared = MagicSpells.getGlobalRadius();
        }
        this.radiusSquared *= this.radiusSquared;
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.callTargetEvents = this.getConfigBoolean("call-target-events", true);
        this.addVelocityInstead = this.getConfigBoolean("add-velocity-instead", false);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Block block = this.getTargetedBlock(livingEntity, power);
            if (block != null && !BlockUtils.isAir(block.getType())) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, block.getLocation(), power);
                EventUtil.call(event);
                if (event.isCancelled()) {
                    block = null;
                } else {
                    block = event.getTargetLocation().getBlock();
                    power = event.getPower();
                }
            }
            if (block == null || BlockUtils.isAir(block.getType())) {
                return this.noTarget(livingEntity);
            }
            this.knockback(livingEntity, block.getLocation().add(0.5, 0.0, 0.5), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.knockback(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        this.knockback(null, target, power);
        return true;
    }

    private void knockback(LivingEntity livingEntity, Location location, float basePower) {
        if (location == null) {
            return;
        }
        if (location.getWorld() == null) {
            return;
        }
        location = location.clone().add(0.0, (double)this.yOffset, 0.0);
        List entities = location.getWorld().getLivingEntities();
        Vector t = location.toVector();
        for (LivingEntity entity : entities) {
            if (livingEntity == null && !this.validTargetList.canTarget((Entity)entity) || livingEntity != null && !this.validTargetList.canTarget(livingEntity, (Entity)entity) || !entity.getLocation().getWorld().equals(location.getWorld()) || entity.getLocation().distanceSquared(location) > this.radiusSquared) continue;
            float power = basePower;
            if (this.callTargetEvents && livingEntity != null) {
                SpellTargetEvent event = new SpellTargetEvent(this, livingEntity, entity, power);
                EventUtil.call(event);
                if (event.isCancelled()) continue;
                power = event.getPower();
            }
            Vector e = entity.getLocation().toVector();
            Vector v = e.subtract(t).normalize().multiply(this.force * power);
            if (this.force != 0.0f) {
                v.setY(v.getY() * (double)(this.yForce * power));
            } else {
                v.setY(this.yForce * power);
            }
            if (v.getY() > (double)this.maxYForce) {
                v.setY(this.maxYForce);
            }
            v = Util.makeFinite(v);
            if (this.addVelocityInstead) {
                entity.setVelocity(entity.getVelocity().add(v));
            } else {
                entity.setVelocity(v);
            }
            if (livingEntity != null) {
                this.playSpellEffectsTrail(livingEntity.getLocation(), entity.getLocation());
            }
            this.playSpellEffects(EffectPosition.TARGET, (Entity)entity);
        }
        this.playSpellEffects(EffectPosition.SPECIAL, location);
        if (livingEntity != null) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
    }

    private boolean forcebombutil(LivingEntity caster, LivingEntity target, float power) {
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
        this.forcebombutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.forcebombutil(null, target, power);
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
