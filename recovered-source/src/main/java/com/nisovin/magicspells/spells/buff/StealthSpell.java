/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityTargetEvent
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityTargetEvent;

public class StealthSpell
extends BuffSpell {
    private final Set<UUID> stealthy = new HashSet<UUID>();

    public StealthSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.stealthy.add(entity.getUniqueId());
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.stealthy.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.stealthy.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        this.stealthy.clear();
    }

    @EventHandler(ignoreCancelled=true)
    public void onEntityTarget(EntityTargetEvent event) {
        if (!(event.getTarget() instanceof LivingEntity)) {
            return;
        }
        LivingEntity target = (LivingEntity)event.getTarget();
        if (!this.isActive(target)) {
            return;
        }
        if (this.isExpired(target)) {
            this.turnOff(target);
            return;
        }
        this.addUseAndChargeCost(target);
        event.setCancelled(true);
    }
}

