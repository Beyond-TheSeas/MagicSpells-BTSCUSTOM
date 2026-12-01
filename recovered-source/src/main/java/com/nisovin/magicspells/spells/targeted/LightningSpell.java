/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LightningStrike
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.CreeperPowerEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.PigZapEvent
 *  org.bukkit.metadata.FixedMetadataValue
 *  org.bukkit.metadata.MetadataValue
 *  org.bukkit.plugin.Plugin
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
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Iterator;
import java.util.List;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LightningStrike;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.CreeperPowerEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.PigZapEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;

public class LightningSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final double additionalDamage = this.getConfigFloat("additional-damage", 0.0f);
    private final boolean zapPigs;
    private final boolean noDamage;
    private final boolean checkPlugins;
    private final boolean chargeCreepers;
    private final boolean requireEntityTarget;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor = this.getConfigBoolean("ignore-armor", false);
    private final boolean avoidDamageModification;

    public LightningSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.zapPigs = this.getConfigBoolean("zap-pigs", true);
        this.noDamage = this.getConfigBoolean("no-damage", false);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.chargeCreepers = this.getConfigBoolean("charge-creepers", true);
        this.requireEntityTarget = this.getConfigBoolean("require-entity-target", false);
    }

    /*
     * WARNING - void declaration
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state != Spell.SpellCastState.NORMAL) return Spell.PostCastAction.HANDLE_NORMALLY;
        LivingEntity entityTarget = null;
        Block block = null;
        if (this.requireEntityTarget) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo != null) {
                entityTarget = targetInfo.getTarget();
                power = targetInfo.getPower();
            }
            if (this.checkPlugins) {
                MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)livingEntity, (Entity)entityTarget, EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0 + this.additionalDamage);
                EventUtil.call((Event)event);
                if (event.isCancelled()) {
                    entityTarget = null;
                }
            }
            if (entityTarget == null) return this.noTarget(livingEntity);
            block = entityTarget.getLocation().getBlock();
            if (this.additionalDamage > 0.0) {
                double damageToApply = this.additionalDamage * (double)power;
                LivingEntity targetForDamage = entityTarget;
                MagicSpells.runWithMmoItemsDamageBypass(targetForDamage, () -> targetForDamage.damage(damageToApply, (Entity)livingEntity));
            }
        } else {
            try {
                block = this.getTargetedBlock(livingEntity, power);
            }
            catch (IllegalStateException e) {
                DebugHandler.debugIllegalState(e);
                block = null;
            }
            if (block != null) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, block.getLocation(), power);
                EventUtil.call(event);
                if (event.isCancelled()) {
                    block = null;
                } else {
                    block = event.getTargetLocation().getBlock();
                }
            }
        }
        if (block == null) return this.noTarget(livingEntity);
        this.lightning(block.getLocation());
        this.playSpellEffects((Entity)livingEntity, block.getLocation());
        if (entityTarget == null) return Spell.PostCastAction.HANDLE_NORMALLY;
        this.sendMessages(livingEntity, entityTarget, args2);
        return Spell.PostCastAction.NO_MESSAGES;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.lightning(target);
        this.playSpellEffects((Entity)caster, target);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        this.lightning(target);
        this.playSpellEffects(EffectPosition.CASTER, target);
        return true;
    }

    private void lightning(Location target) {
        if (this.noDamage) {
            target.getWorld().strikeLightningEffect(target);
        } else {
            LightningStrike strike = target.getWorld().strikeLightning(target);
            strike.setMetadata("MS" + this.internalName, (MetadataValue)new FixedMetadataValue((Plugin)MagicSpells.plugin, (Object)new ChargeOption(this.chargeCreepers, this.zapPigs)));
        }
    }

    @EventHandler
    public void onCreeperCharge(CreeperPowerEvent event) {
        block2: {
            MetadataValue val;
            ChargeOption option;
            LightningStrike strike = event.getLightning();
            if (strike == null) {
                return;
            }
            List data = strike.getMetadata("MS" + this.internalName);
            if (data == null || data.isEmpty()) {
                return;
            }
            Iterator iterator2 = data.iterator();
            if (!iterator2.hasNext() || (option = (ChargeOption)(val = (MetadataValue)iterator2.next()).value()).chargeCreeper) break block2;
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onPigZap(PigZapEvent event) {
        LightningStrike strike = event.getLightning();
        if (strike == null) {
            return;
        }
        List<MetadataValue> data = strike.getMetadata("MS" + this.internalName);
        if (data == null || data.isEmpty()) {
            return;
        }
        for (MetadataValue val : data) {
            ChargeOption option = (ChargeOption)val.value();
            if (option.changePig) continue;
            event.setCancelled(true);
        }
    }

    private boolean lightningutil(LivingEntity caster, LivingEntity target, float power) {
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
        this.lightningutil(caster, target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.lightningutil(null, target, power);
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

    private static class ChargeOption {
        private final boolean changePig;
        private final boolean chargeCreeper;

        private ChargeOption(boolean creeper, boolean pigmen) {
            this.changePig = pigmen;
            this.chargeCreeper = creeper;
        }
    }
}
