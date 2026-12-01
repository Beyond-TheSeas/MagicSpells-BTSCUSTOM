/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerBedLeaveEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerBedLeaveEvent;

public class LeaveBedListener
extends PassiveListener {
    @Override
    public void initialize(String var) {
    }

    @EventHandler
    @OverridePriority
    public void onDeath(PlayerBedLeaveEvent event) {
        if (!this.hasSpell((LivingEntity)event.getPlayer())) {
            return;
        }
        this.passiveSpell.activate((LivingEntity)event.getPlayer());
    }
}

