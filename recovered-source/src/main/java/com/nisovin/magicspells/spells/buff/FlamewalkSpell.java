/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;

public class FlamewalkSpell
extends BuffSpell {
    private final Map<UUID, Float> flamewalkers;
    private int radius = this.getConfigInt("radius", 8);
    private final int fireTicks = this.getConfigInt("fire-ticks", 80);
    private final int tickInterval = this.getConfigInt("tick-interval", 100);
    private final boolean checkPlugins = this.getConfigBoolean("check-plugins", true);
    private Burner burner;

    public FlamewalkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.radius > MagicSpells.getGlobalRadius()) {
            this.radius = MagicSpells.getGlobalRadius();
        }
        this.flamewalkers = new HashMap<UUID, Float>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.flamewalkers.put(entity.getUniqueId(), Float.valueOf(power));
        if (this.burner == null) {
            this.burner = new Burner();
        }
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.flamewalkers.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.flamewalkers.remove(entity.getUniqueId());
        if (!this.flamewalkers.isEmpty()) {
            return;
        }
        if (this.burner == null) {
            return;
        }
        this.burner.stop();
        this.burner = null;
    }

    @Override
    protected void turnOff() {
        this.flamewalkers.clear();
        if (this.burner == null) {
            return;
        }
        this.burner.stop();
        this.burner = null;
    }

    private class Burner
    implements Runnable {
        private final int taskId;

        private Burner() {
            this.taskId = MagicSpells.scheduleRepeatingTask(this, FlamewalkSpell.this.tickInterval, FlamewalkSpell.this.tickInterval);
        }

        public void stop() {
            MagicSpells.cancelTask(this.taskId);
        }

        @Override
        public void run() {
            for (UUID id : FlamewalkSpell.this.flamewalkers.keySet()) {
                Entity entity = Bukkit.getEntity((UUID)id);
                if (!(entity instanceof LivingEntity)) continue;
                LivingEntity livingEntity = (LivingEntity)entity;
                if (FlamewalkSpell.this.isExpired(livingEntity)) {
                    FlamewalkSpell.this.turnOff(livingEntity);
                    continue;
                }
                float power = ((Float)FlamewalkSpell.this.flamewalkers.get(livingEntity.getUniqueId())).floatValue();
                FlamewalkSpell.this.playSpellEffects(EffectPosition.DELAYED, (Entity)livingEntity);
                List entities = livingEntity.getNearbyEntities((double)FlamewalkSpell.this.radius, (double)FlamewalkSpell.this.radius, (double)FlamewalkSpell.this.radius);
                for (Entity target : entities) {
                    if (!(target instanceof LivingEntity) || FlamewalkSpell.this.validTargetList != null && !FlamewalkSpell.this.validTargetList.canTarget(target) || livingEntity.equals(target)) continue;
                    if (FlamewalkSpell.this.checkPlugins) {
                        MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)livingEntity, entity, EntityDamageEvent.DamageCause.ENTITY_ATTACK, 1.0);
                        EventUtil.call((Event)event);
                        if (event.isCancelled()) continue;
                    }
                    target.setFireTicks(Math.round((float)FlamewalkSpell.this.fireTicks * power));
                    FlamewalkSpell.this.addUseAndChargeCost(livingEntity);
                    FlamewalkSpell.this.playSpellEffects(EffectPosition.TARGET, target);
                    FlamewalkSpell.this.playSpellEffectsTrail(livingEntity.getLocation(), target.getLocation());
                }
            }
        }
    }
}

