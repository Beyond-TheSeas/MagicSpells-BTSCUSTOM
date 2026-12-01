/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package com.nisovin.magicspells.spells.buff;

import catt.snoop.magicspell112.events.SpellApplyDamageEvent;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.bukkit.EntityEffect;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityDamageEvent;

public class DamageEmpowerSpell
extends BuffSpell {
    private final Set<UUID> empowered;
    private final SpellFilter filter;
    private final float damageMultiplier = this.getConfigFloat("damage-multiplier", 1.5f);
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public DamageEmpowerSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> tagList = this.getConfigStringList("spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.empowered = new HashSet<UUID>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.empowered.add(entity.getUniqueId());
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.empowered.contains(entity.getUniqueId());
    }

    @Override
    protected void turnOffBuff(LivingEntity entity) {
        this.empowered.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.empowered.clear();
    }

    @EventHandler(priority=EventPriority.HIGHEST)
    public void onSpellApplyDamage(SpellApplyDamageEvent event) {
        LivingEntity caster = event.getCaster();
        if (!this.isActive(caster)) {
            return;
        }
        if (!this.filter.check(event.getSpell())) {
            return;
        }
        this.addUseAndChargeCost(caster);
        event.applyDamageModifier(this.damageMultiplier);
    }

    private boolean damageempowerutil(LivingEntity caster, LivingEntity target, float power) {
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

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.damageempowerutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.damageempowerutil(null, target, power);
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
