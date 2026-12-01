/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerToggleSneakEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class StartSneakListener
extends PassiveListener {
    @Override
    public void initialize(String var) {
    }

    @EventHandler
    @OverridePriority
    public void onSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) {
            return;
        }
        if (!this.hasSpell((LivingEntity)event.getPlayer())) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)event.getPlayer());
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

