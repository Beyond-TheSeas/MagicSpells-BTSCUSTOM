/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerSwapHandItemsEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;

public class OffhandSwapListener
extends PassiveListener {
    int action = 0;
    ItemStack itemFilter;

    @Override
    public void initialize(String var) {
        if (var != null && !var.isEmpty()) {
            MagicItem magicItem;
            String[] splits = var.split(" ");
            if (!splits[0].equals("null")) {
                int n = this.action = splits[0].equalsIgnoreCase("to") ? 1 : 2;
            }
            if ((magicItem = MagicItems.getMagicItemFromString(splits[1])) != null) {
                this.itemFilter = magicItem.getItemStack();
            }
        }
    }

    @EventHandler
    @OverridePriority
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (this.itemFilter != null) {
            MagicItemData itemData;
            ItemStack itemFrom;
            ItemStack itemTo = this.action != 2 ? event.getOffHandItem() : null;
            ItemStack itemStack = itemFrom = this.action != 1 ? event.getMainHandItem() : null;
            if (itemTo == null && itemFrom == null) {
                return;
            }
            MagicItemData currentItemData = MagicItems.getMagicItemDataFromItemStack(this.itemFilter);
            if (currentItemData == null) {
                return;
            }
            boolean toMatches = false;
            boolean fromMatches = false;
            if (itemTo != null && (itemData = MagicItems.getMagicItemDataFromItemStack(itemTo)) != null) {
                toMatches = currentItemData.equals(itemData);
            }
            if (itemFrom != null && (itemData = MagicItems.getMagicItemDataFromItemStack(itemFrom)) != null) {
                fromMatches = currentItemData.equals(itemData);
            }
            if (!toMatches && !fromMatches) {
                return;
            }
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
}

