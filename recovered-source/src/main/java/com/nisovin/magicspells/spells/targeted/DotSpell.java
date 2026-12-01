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
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.PlayerDeathEvent
 */
package com.nisovin.magicspells.spells.targeted;

import catt.snoop.magicspell112.events.SpellApplyDamageEvent;
import catt.snoop.magicspell112.spells.SpellDamageSpell;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellUtil;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.EntityEffect;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PlayerDeathEvent;

public class DotSpell
extends TargetedSpell
implements TargetedEntitySpell,
SpellDamageSpell {
    private final Map<UUID, Dot> activeDots;
    private final int delay = this.getConfigInt("delay", 1);
    private final int interval = this.getConfigInt("interval", 20);
    private final int duration = this.getConfigInt("duration", 200);
    private final float damage = this.getConfigFloat("damage", 2.0f);
    private final String eqDamage = this.getConfigString("eqDamage", null);
    private final boolean preventKnockback;
    private final String spellDamageType;
    private EntityDamageEvent.DamageCause damageType;
    private final boolean ignoreArmor = this.getConfigBoolean("ignore-armor", false);
    private final boolean checkPlugins = this.getConfigBoolean("check-plugins", true);
    private final boolean avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);

    public DotSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.preventKnockback = this.getConfigBoolean("prevent-knockback", false);
        this.spellDamageType = this.getConfigString("spell-damage-type", "");
        String damageTypeName = this.getConfigString("damage-type", "ENTITY_ATTACK");
        try {
            this.damageType = EntityDamageEvent.DamageCause.valueOf((String)damageTypeName.toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            DebugHandler.debugBadEnumValue(EntityDamageEvent.DamageCause.class, damageTypeName);
            this.damageType = EntityDamageEvent.DamageCause.ENTITY_ATTACK;
        }
        this.activeDots = new HashMap<UUID, Dot>();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            this.applyDot(livingEntity, targetInfo.getTarget(), targetInfo.getPower());
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.applyDot(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.applyDot(null, target, power);
        return true;
    }

    @Override
    public String getSpellDamageType() {
        return this.spellDamageType;
    }

    public boolean isActive(LivingEntity entity) {
        return this.activeDots.containsKey(entity.getUniqueId());
    }

    public void cancelDot(LivingEntity entity) {
        if (!this.isActive(entity)) {
            return;
        }
        Dot dot = this.activeDots.get(entity.getUniqueId());
        dot.cancel();
    }

    private void applyDot(LivingEntity caster, LivingEntity target, float power) {
        Dot dot = this.activeDots.get(target.getUniqueId());
        if (dot != null) {
            dot.dur = 0;
            dot.power = power;
        } else {
            dot = new Dot(caster, target, power);
            this.activeDots.put(target.getUniqueId(), dot);
        }
        if (caster != null) {
            this.playSpellEffects((Entity)caster, (Entity)target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        }
    }

    @EventHandler
    private void onDeath(PlayerDeathEvent event) {
        Dot dot = this.activeDots.get(event.getEntity().getUniqueId());
        if (dot != null) {
            dot.cancel();
        }
    }

    private class Dot
    implements Runnable {
        private final LivingEntity caster;
        private final LivingEntity target;
        private float power;
        private final int taskId;
        private int dur = 0;

        private Dot(LivingEntity caster, LivingEntity target, float power) {
            this.caster = caster;
            this.target = target;
            this.power = power;
            this.taskId = MagicSpells.scheduleRepeatingTask(this, DotSpell.this.delay, DotSpell.this.interval);
        }

        @Override
        public void run() {
            this.dur += DotSpell.this.interval;
            if (this.dur > DotSpell.this.duration) {
                this.cancel();
                return;
            }
            if (this.target.isDead() || !this.target.isValid()) {
                this.cancel();
                return;
            }
            double dam = this.caster instanceof Player ? SpellUtil.calcDamage((Player)this.caster, DotSpell.this.eqDamage, DotSpell.this.damage, this.power) : (double)(DotSpell.this.damage * this.power);
            SpellApplyDamageEvent event = new SpellApplyDamageEvent(DotSpell.this, this.caster, this.target, dam, DotSpell.this.damageType, DotSpell.this.spellDamageType);
            EventUtil.call(event);
            dam = event.getFinalDamage();
            if (DotSpell.this.preventKnockback) {
                MagicSpellsEntityDamageByEntityEvent devent = new MagicSpellsEntityDamageByEntityEvent((Entity)this.caster, (Entity)this.target, DotSpell.this.damageType, dam);
                EventUtil.call((Event)devent);
                if (!devent.isCancelled()) {
                    MagicSpells.runWithMmoItemsDamageBypass(this.target, () -> this.target.damage(devent.getDamage(), (Entity)this.caster));
                }
            } else {
                double damageToApply = dam;
                MagicSpells.runWithMmoItemsDamageBypass(this.target, () -> this.target.damage(damageToApply, (Entity)this.caster));
            }
            this.target.setNoDamageTicks(0);
            DotSpell.this.playSpellEffects(EffectPosition.DELAYED, (Entity)this.target);
        }

        private void cancel() {
            MagicSpells.cancelTask(this.taskId);
            DotSpell.this.activeDots.remove(this.target.getUniqueId());
        }

        private boolean dotutil(LivingEntity caster, LivingEntity target, float power) {
            double dam = this.calcDamage((Player)caster, DotSpell.this.damage, power);
            if (caster != null && DotSpell.this.checkPlugins && dam > 0.0) {
                MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, dam);
                EventUtil.call((Event)event);
                if (event.isCancelled()) {
                    return false;
                }
                if (!DotSpell.this.avoidDamageModification) {
                    dam = event.getDamage();
                }
            }
            if (dam > 0.0) {
                if (DotSpell.this.ignoreArmor) {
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
            if (DotSpell.this.eqDamage == null) {
                return damage * (double)power;
            }
            Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, DotSpell.this.eqDamage));
            BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
            return result.doubleValue() * (double)power;
        }
    }
}
