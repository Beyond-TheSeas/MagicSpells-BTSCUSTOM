/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDeathEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;

public class DeathListener
extends PassiveListener {
    @Override
    public void initialize(String var) {
    }

    @EventHandler
    @OverridePriority
    public void onDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!this.canTrigger(entity)) {
            return;
        }
        if (!this.hasSpell(entity)) {
            return;
        }
        this.passiveSpell.activate(entity);
    }
}

