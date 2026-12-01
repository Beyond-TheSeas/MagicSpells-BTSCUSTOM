/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.util.managers;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.BuffSpell;
import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.entity.LivingEntity;

public class BuffManager {
    private Map<LivingEntity, Set<BuffSpell>> activeBuffs;
    private final int interval;
    private Monitor monitor;

    public BuffManager(int interval) {
        this.interval = interval;
        this.activeBuffs = new ConcurrentHashMap<LivingEntity, Set<BuffSpell>>();
        this.monitor = new Monitor();
    }

    public void addBuff(LivingEntity entity, BuffSpell spell) {
        Set buffs = this.activeBuffs.computeIfAbsent(entity, s -> new HashSet());
        if (buffs == null) {
            throw new IllegalStateException("buffs should not be null here");
        }
        buffs.add(spell);
        this.monitor.run();
    }

    public void removeBuff(LivingEntity entity, BuffSpell spell) {
        Set<BuffSpell> buffs = this.activeBuffs.get(entity);
        if (buffs == null) {
            return;
        }
        buffs.remove(spell);
        if (buffs.isEmpty()) {
            this.activeBuffs.remove(entity);
        }
    }

    public Map<LivingEntity, Set<BuffSpell>> getActiveBuffs() {
        return this.activeBuffs;
    }

    public Set<BuffSpell> getActiveBuffs(LivingEntity entity) {
        return this.activeBuffs.get(entity);
    }

    public void turnOff() {
        MagicSpells.cancelTask(this.monitor.taskId);
        this.monitor = null;
        this.activeBuffs.clear();
        this.activeBuffs = null;
    }

    private class Monitor
    implements Runnable {
        private final int taskId;

        private Monitor() {
            this.taskId = MagicSpells.scheduleRepeatingTask(this, BuffManager.this.interval, BuffManager.this.interval);
        }

        @Override
        public void run() {
            NoMagicZoneManager zoneManager = MagicSpells.getNoMagicZoneManager();
            if (zoneManager == null) {
                return;
            }
            for (LivingEntity entity : BuffManager.this.activeBuffs.keySet()) {
                if (entity == null || !entity.isValid()) continue;
                HashSet buffs = new HashSet((Collection)BuffManager.this.activeBuffs.get(entity));
                for (BuffSpell spell : buffs) {
                    if (spell.isExpired(entity)) {
                        spell.turnOff(entity);
                    }
                    if (!zoneManager.willFizzle(entity, (Spell)spell)) continue;
                    spell.turnOff(entity);
                }
            }
        }

        public void stop() {
            MagicSpells.cancelTask(this.taskId);
        }
    }
}

