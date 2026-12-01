/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.HumanEntity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.inventory.InventoryCloseEvent
 *  org.bukkit.event.inventory.InventoryOpenEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.EnumSet;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;

public class InventoryActionListener
extends PassiveListener {
    private final EnumSet<InventoryAction> actions = EnumSet.noneOf(InventoryAction.class);

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String s : split = var.replace(" ", "").split(",")) {
            try {
                InventoryAction action = InventoryAction.valueOf(s.toUpperCase());
                this.actions.add(action);
            }
            catch (Exception exception) {
                // empty catch block
            }
        }
    }

    @EventHandler
    @OverridePriority
    public void onInventoryOpen(InventoryOpenEvent event) {
        if (!this.actions.isEmpty() && !this.actions.contains((Object)InventoryAction.OPEN)) {
            return;
        }
        HumanEntity humanEntity = event.getPlayer();
        if (!(humanEntity instanceof Player)) {
            return;
        }
        Player player = (Player)humanEntity;
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)player);
        if (!this.cancelDefaultAction(casted)) {
            return;
        }
        event.setCancelled(true);
    }

    @EventHandler
    @OverridePriority
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!this.actions.isEmpty() && !this.actions.contains((Object)InventoryAction.CLOSE)) {
            return;
        }
        HumanEntity humanEntity = event.getPlayer();
        if (!(humanEntity instanceof Player)) {
            return;
        }
        Player player = (Player)humanEntity;
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        this.passiveSpell.activate((LivingEntity)player);
    }

    private static enum InventoryAction {
        OPEN,
        CLOSE;

    }
}

