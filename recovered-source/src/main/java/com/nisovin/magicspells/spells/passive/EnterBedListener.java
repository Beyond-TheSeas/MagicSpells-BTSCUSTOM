/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerBedEnterEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerBedEnterEvent;

public class EnterBedListener
extends PassiveListener {
    @Override
    public void initialize(String var) {
    }

    @EventHandler
    @OverridePriority
    public void onDeath(PlayerBedEnterEvent event) {
        Player player = event.getPlayer();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)player);
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

