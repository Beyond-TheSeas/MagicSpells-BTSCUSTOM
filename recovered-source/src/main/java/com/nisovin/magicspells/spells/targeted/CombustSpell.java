/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package com.nisovin.magicspells.spells.targeted;

import catt.snoop.magicspell112.events.SpellApplyDamageEvent;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellUtil;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;

public class CombustSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final Map<UUID, CombustData> combusting;
    private final int fireTicks = this.getConfigInt("fire-ticks", 100);
    private final int fireTickDamage = this.getConfigInt("fire-tick-damage", 1);
    private final String eqFireTickDamage = this.getConfigString("eq-fire-tick-damage", null);
    private final boolean checkPlugins = this.getConfigBoolean("check-plugins", true);
    private final boolean preventImmunity = this.getConfigBoolean("prevent-immunity", true);

    public CombustSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.combusting = new HashMap<UUID, CombustData>();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            boolean combusted = this.combust(livingEntity, target.getTarget(), target.getPower());
            if (!combusted) {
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
        return this.combust(caster, target, power);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        return this.combust(null, target, power);
    }

    private boolean combust(LivingEntity livingEntity, LivingEntity target, float power) {
        if (this.checkPlugins && livingEntity != null) {
            MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)livingEntity, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0);
            EventUtil.call((Event)event);
            if (event.isCancelled()) {
                return false;
            }
        }
        int duration = Math.round((float)this.fireTicks * power);
        this.combusting.put(target.getUniqueId(), new CombustData(livingEntity, power));
        EventUtil.call(new SpellApplyDamageEvent(this, livingEntity, target, this.fireTickDamage, EntityDamageEvent.DamageCause.FIRE_TICK, ""));
        target.setFireTicks(duration);
        if (livingEntity != null) {
            this.playSpellEffects((Entity)livingEntity, (Entity)target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        }
        MagicSpells.scheduleDelayedTask(() -> {
            CombustData data = this.combusting.get(target.getUniqueId());
            if (data != null) {
                this.combusting.remove(target.getUniqueId());
            }
        }, duration + 2);
        return true;
    }

    @EventHandler(ignoreCancelled=true)
    public void onEntityDamage(EntityDamageEvent event) {
        if (event.getCause() != EntityDamageEvent.DamageCause.FIRE_TICK) {
            return;
        }
        Entity entity = event.getEntity();
        CombustData data = this.combusting.get(entity.getUniqueId());
        if (data == null) {
            return;
        }
        event.setDamage((double)Math.round(data.caster instanceof Player ? SpellUtil.calcDamage((Player)data.caster, this.eqFireTickDamage, this.fireTickDamage, data.power) : (double)((float)this.fireTickDamage * data.power)));
        if (this.preventImmunity) {
            MagicSpells.scheduleDelayedTask(() -> ((LivingEntity)entity).setNoDamageTicks(0), 0);
        }
    }

    public int getDuration() {
        return this.fireTicks;
    }

    private class CombustData {
        private final LivingEntity caster;
        private final float power;

        CombustData(LivingEntity caster, float power) {
            this.caster = caster;
            this.power = power;
        }
    }
}

