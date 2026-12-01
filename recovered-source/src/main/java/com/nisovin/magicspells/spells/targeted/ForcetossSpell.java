/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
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
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.bukkit.EntityEffect;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class ForcetossSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final int damage = this.getConfigInt("damage", 0);
    private final float vForce;
    private final float hForce;
    private final float rotation;
    private final boolean checkPlugins;
    private final boolean powerAffectsForce;
    private final boolean addVelocityInstead;
    private final boolean avoidDamageModification;
    private final String eqDamage;
    private final boolean ignoreArmor = this.getConfigBoolean("ignore-armor", false);

    public ForcetossSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.vForce = this.getConfigFloat("vertical-force", 10.0f) / 10.0f;
        this.hForce = this.getConfigFloat("horizontal-force", 20.0f) / 10.0f;
        this.rotation = this.getConfigFloat("rotation", 0.0f);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.powerAffectsForce = this.getConfigBoolean("power-affects-force", true);
        this.addVelocityInstead = this.getConfigBoolean("add-velocity-instead", false);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", true);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            this.toss(livingEntity, targetInfo.getTarget(), targetInfo.getPower());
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
        this.toss(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private void toss(LivingEntity livingEntity, LivingEntity target, float power) {
        Vector v;
        if (target == null) {
            return;
        }
        if (livingEntity == null) {
            return;
        }
        if (!livingEntity.getLocation().getWorld().equals(target.getLocation().getWorld())) {
            return;
        }
        if (!this.powerAffectsForce) {
            power = 1.0f;
        }
        if (this.damage > 0) {
            double dmg = (float)this.damage * power;
            if (this.checkPlugins) {
                MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)livingEntity, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, this.damage);
                EventUtil.call((Event)event);
                if (!this.avoidDamageModification) {
                    dmg = event.getDamage();
                }
            }
            double damageToApply = dmg;
            MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(damageToApply, (Entity)livingEntity));
        }
        if ((v = livingEntity.equals(target) ? livingEntity.getLocation().getDirection() : target.getLocation().toVector().subtract(livingEntity.getLocation().toVector())) == null) {
            throw new NullPointerException("v");
        }
        v.setY(0).normalize().multiply(this.hForce * power).setY(this.vForce * power);
        if (this.rotation != 0.0f) {
            Util.rotateVector(v, this.rotation);
        }
        v = Util.makeFinite(v);
        if (this.addVelocityInstead) {
            target.setVelocity(target.getVelocity().add(v));
        } else {
            target.setVelocity(v);
        }
        this.playSpellEffects((Entity)livingEntity, (Entity)target);
    }

    private boolean forcetossutil(LivingEntity caster, LivingEntity target, float power) {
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

    private double calcDamage(Player caster, double damage, float power) {
        if (this.eqDamage == null) {
            return damage * (double)power;
        }
        Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, this.eqDamage));
        BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
        return result.doubleValue() * (double)power;
    }
}
