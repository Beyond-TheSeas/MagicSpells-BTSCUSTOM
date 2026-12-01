/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityRegainHealthEvent$RegainReason
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityRegainHealthEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetChecker;
import com.nisovin.magicspells.util.compat.EventUtil;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityRegainHealthEvent;

public class HealSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final double healAmount = this.getConfigFloat("heal-amount", 10.0f);
    private final int healPercent = this.getConfigInt("heal-percent", 0);
    private final boolean checkPlugins;
    private final boolean cancelIfFull;
    private final String strMaxHealth;
    private final ValidTargetChecker checker;

    public HealSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.healPercent < 0 || this.healPercent > 100) {
            MagicSpells.error("HealSpell '" + this.internalName + "' uses heal-percent outside bounds 0-100.");
        }
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.cancelIfFull = this.getConfigBoolean("cancel-if-full", true);
        this.strMaxHealth = this.getConfigString("str-max-health", "%t is already at max health.");
        this.checker = entity -> entity.getHealth() < Util.getMaxHealth(entity);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power, this.checker);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            LivingEntity target = targetInfo.getTarget();
            power = targetInfo.getPower();
            if (this.cancelIfFull && target.getHealth() == Util.getMaxHealth(target)) {
                return this.noTarget(livingEntity, this.formatMessage(this.strMaxHealth, "%t", this.getTargetName(target)));
            }
            boolean healed = this.heal(livingEntity, target, power);
            if (!healed) {
                return this.noTarget(livingEntity);
            }
            this.sendMessages(livingEntity, target, args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (this.validTargetList.canTarget(caster, (Entity)target) && target.getHealth() < Util.getMaxHealth(target)) {
            return this.heal(caster, target, power);
        }
        return false;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (this.validTargetList.canTarget((Entity)target) && target.getHealth() < Util.getMaxHealth(target)) {
            return this.heal(null, target, power);
        }
        return false;
    }

    @Override
    public ValidTargetChecker getValidTargetChecker() {
        return this.checker;
    }

    private boolean heal(LivingEntity livingEntity, LivingEntity target, float power) {
        double health = target.getHealth();
        double amount = this.healPercent == 0 ? this.healAmount * (double)power : (Util.getMaxHealth(livingEntity) - health) * (double)((float)this.healPercent / 100.0f);
        if (this.checkPlugins) {
            MagicSpellsEntityRegainHealthEvent event = new MagicSpellsEntityRegainHealthEvent((Entity)target, amount, EntityRegainHealthEvent.RegainReason.CUSTOM);
            EventUtil.call((Event)event);
            if (event.isCancelled()) {
                return false;
            }
            amount = event.getAmount();
        }
        if ((health += amount) > Util.getMaxHealth(target)) {
            health = Util.getMaxHealth(target);
        }
        target.setHealth(health);
        if (livingEntity == null) {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        } else {
            this.playSpellEffects((Entity)livingEntity, (Entity)target);
        }
        return true;
    }
}

