/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package com.nisovin.magicspells.spells.targeted;

import catt.snoop.magicspell112.events.SpellApplyDamageEvent;
import catt.snoop.magicspell112.spells.SpellDamageSpell;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellUtil;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.CompatBasics;
import com.nisovin.magicspells.util.compat.EventUtil;
import org.bukkit.EntityEffect;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;

public class PainSpell
extends TargetedSpell
implements TargetedEntitySpell,
SpellDamageSpell {
    private final String spellDamageType = this.getConfigString("spell-damage-type", "");
    private EntityDamageEvent.DamageCause damageType;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;
    private final boolean tryAvoidingAntiCheatPlugins;

    public PainSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String damageTypeName = this.getConfigString("damage-type", "ENTITY_ATTACK");
        try {
            this.damageType = EntityDamageEvent.DamageCause.valueOf((String)damageTypeName.toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            DebugHandler.debugBadEnumValue(EntityDamageEvent.DamageCause.class, damageTypeName);
            this.damageType = EntityDamageEvent.DamageCause.ENTITY_ATTACK;
        }
        this.damage = this.getConfigFloat("damage", 4.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", true);
        this.tryAvoidingAntiCheatPlugins = this.getConfigBoolean("try-avoiding-anticheat-plugins", false);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            boolean done = livingEntity instanceof Player ? CompatBasics.exemptAction(() -> this.causePain(livingEntity, (LivingEntity)target.getTarget(), target.getPower()), (Player)livingEntity, CompatBasics.activeExemptionAssistant.getPainExemptions()).booleanValue() : this.causePain(livingEntity, target.getTarget(), target.getPower());
            if (!done) {
                return this.noTarget(livingEntity);
            }
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        return this.causePain(caster, target, power);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        return this.causePain(null, target, power);
    }

    @Override
    public String getSpellDamageType() {
        return this.spellDamageType;
    }

    private boolean causePain(LivingEntity caster, LivingEntity target, float power) {
        double localDamage;
        if (target == null) {
            return false;
        }
        if (target.isDead()) {
            return false;
        }
        double d = localDamage = caster instanceof Player ? SpellUtil.calcDamage((Player)caster, this.eqDamage, this.damage, power) : this.damage * (double)power;
        if (this.checkPlugins) {
            MagicSpellsEntityDamageByEntityEvent damageEvent = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, this.damageType, localDamage);
            EventUtil.call((Event)damageEvent);
            if (damageEvent.isCancelled()) {
                return false;
            }
            if (!this.avoidDamageModification) {
                localDamage = damageEvent.getDamage();
            }
            target.setLastDamageCause(damageEvent);
        }
        SpellApplyDamageEvent event = new SpellApplyDamageEvent(this, caster, target, localDamage, this.damageType, this.spellDamageType);
        EventUtil.call((Event)event);
        localDamage = ((SpellApplyDamageEvent)event).getFinalDamage();
        if (this.ignoreArmor) {
            double health = target.getHealth();
            if (health > Util.getMaxHealth(target)) {
                health = Util.getMaxHealth(target);
            }
            if ((health -= localDamage) < 0.0) {
                health = 0.0;
            }
            if (health > Util.getMaxHealth(target)) {
                health = Util.getMaxHealth(target);
            }
            if (health == 0.0 && caster instanceof Player) {
                MagicSpells.getVolatileCodeHandler().setKiller(target, (Player)caster);
            }
            target.setHealth(health);
            if (!this.tryAvoidingAntiCheatPlugins) {
                MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(0.0, (Entity)caster));
            }
            this.playSpellEffects((Entity)caster, (Entity)target);
            target.playEffect(EntityEffect.HURT);
            return true;
        }
        if (this.tryAvoidingAntiCheatPlugins) {
            double damageToApply = localDamage;
            MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(damageToApply));
        } else {
            double damageToApply = localDamage;
            MagicSpells.runWithMmoItemsDamageBypass(target, () -> target.damage(damageToApply, (Entity)caster));
        }
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

}
