/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package com.nisovin.magicspells.spells.targeted;

import catt.snoop.magicspell112.events.SpellApplyDamageEvent;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class PotionEffectSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final PotionEffectType type = Util.getPotionEffectType(this.getConfigString("type", "1"));
    private final int duration = this.getConfigInt("duration", 0);
    private final String eqDuration = this.getConfigString("eqDuration", null);
    private final int strength = this.getConfigInt("strength", 0);
    private final boolean hidden = this.getConfigBoolean("hidden", false);
    private final boolean ambient = this.getConfigBoolean("ambient", false);
    private final boolean targeted = this.getConfigBoolean("targeted", false);
    private final boolean spellPowerAffectsDuration = this.getConfigBoolean("spell-power-affects-duration", true);
    private final boolean spellPowerAffectsStrength = this.getConfigBoolean("spell-power-affects-strength", true);

    public PotionEffectSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    public PotionEffectType getPotionType() {
        return this.type;
    }

    public int getDuration() {
        return this.duration;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            LivingEntity target = null;
            if (this.targeted) {
                TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
                if (targetInfo != null) {
                    target = targetInfo.getTarget();
                    power = targetInfo.getPower();
                }
            } else {
                target = livingEntity;
            }
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            int localDuration = this.duration;
            if (this.eqDuration != null) {
                Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements((Player)livingEntity, this.eqDuration));
                BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
                localDuration = Math.round(Math.round(result.doubleValue()));
            }
            int dur = this.spellPowerAffectsDuration ? Math.round((float)localDuration * power) : localDuration;
            int str = this.spellPowerAffectsStrength ? Math.round((float)this.strength * power) : this.strength;
            this.applyPotionEffect(livingEntity, target, new PotionEffect(this.type, dur, str, this.ambient, !this.hidden));
            if (this.targeted) {
                this.playSpellEffects((Entity)livingEntity, (Entity)target);
            } else {
                this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
            }
            this.sendMessages(livingEntity, target, args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        int localDuration = this.duration;
        if (this.eqDuration != null) {
            Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements((Player)caster, this.eqDuration));
            BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
            localDuration = Math.round(Math.round(result.doubleValue()));
        }
        int dur = this.spellPowerAffectsDuration ? Math.round((float)localDuration * power) : localDuration;
        int str = this.spellPowerAffectsStrength ? Math.round((float)this.strength * power) : this.strength;
        PotionEffect effect = new PotionEffect(this.type, dur, str, this.ambient, !this.hidden);
        if (this.targeted) {
            this.applyPotionEffect(caster, target, effect);
            this.playSpellEffects((Entity)caster, (Entity)target);
        } else {
            this.applyPotionEffect(caster, caster, effect);
            this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        }
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        int dur = this.spellPowerAffectsDuration ? Math.round((float)this.duration * power) : this.duration;
        int str = this.spellPowerAffectsStrength ? Math.round((float)this.strength * power) : this.strength;
        PotionEffect effect = new PotionEffect(this.type, dur, str, this.ambient, !this.hidden);
        this.applyPotionEffect(null, target, effect);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    private void applyPotionEffect(LivingEntity caster, LivingEntity target, PotionEffect effect) {
        EntityDamageEvent.DamageCause cause = null;
        if (effect.getType() == PotionEffectType.POISON) {
            cause = EntityDamageEvent.DamageCause.POISON;
        } else if (effect.getType() == PotionEffectType.WITHER) {
            cause = EntityDamageEvent.DamageCause.WITHER;
        }
        if (cause != null) {
            EventUtil.call(new SpellApplyDamageEvent(this, caster, target, effect.getAmplifier(), cause, ""));
        }
        target.addPotionEffect(effect, true);
    }
}

