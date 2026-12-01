/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.inventory.InventoryAction
 *  org.bukkit.event.inventory.InventoryClickEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public class InventoryClickListener
extends PassiveListener {
    private MagicClick click;

    @Override
    public void initialize(String var) {
        InventoryAction action = null;
        ItemStack itemCurrent = null;
        ItemStack itemCursor = null;
        if (var != null && !var.isEmpty()) {
            MagicItem magicItem;
            String[] splits = var.split(" ");
            if (!splits[0].equals("null")) {
                action = InventoryAction.valueOf((String)splits[0].toUpperCase());
            }
            if (splits.length > 1 && !splits[1].equals("null") && (magicItem = MagicItems.getMagicItemFromString(splits[1])) != null) {
                itemCurrent = magicItem.getItemStack();
            }
            if (splits.length > 2 && (magicItem = MagicItems.getMagicItemFromString(splits[2])) != null) {
                itemCursor = magicItem.getItemStack();
            }
        }
        this.click = new MagicClick(action, itemCurrent, itemCursor);
    }

    @EventHandler
    @OverridePriority
    public void onInvClick(InventoryClickEvent event) {
        boolean casted;
        MagicItemData itemData;
        ItemStack item;
        Player player = Bukkit.getPlayer((UUID)event.getWhoClicked().getUniqueId());
        if (player == null) {
            return;
        }
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (this.click.action != null && !event.getAction().equals((Object)this.click.action)) {
            return;
        }
        if (this.click.itemCurrent != null) {
            item = event.getCurrentItem();
            if (item == null) {
                return;
            }
            itemData = MagicItems.getMagicItemDataFromItemStack(item);
            if (itemData == null) {
                return;
            }
            MagicItemData currentItemData = MagicItems.getMagicItemDataFromItemStack(this.click.itemCurrent);
            if (currentItemData == null) {
                return;
            }
            if (!currentItemData.equals(itemData)) {
                return;
            }
        }
        if (this.click.itemCursor != null) {
            item = event.getCursor();
            if (item == null) {
                return;
            }
            itemData = MagicItems.getMagicItemDataFromItemStack(item);
            if (itemData == null) {
                return;
            }
            MagicItemData cursorItemData = MagicItems.getMagicItemDataFromItemStack(this.click.itemCursor);
            if (cursorItemData == null) {
                return;
            }
            if (!itemData.equals(cursorItemData)) {
                return;
            }
        }
        if (!this.cancelDefaultAction(casted = this.passiveSpell.activate((LivingEntity)player))) {
            return;
        }
        event.setCancelled(true);
    }

    private static class MagicClick {
        private final InventoryAction action;
        private final ItemStack itemCurrent;
        private final ItemStack itemCursor;

        private MagicClick(InventoryAction action, ItemStack itemCurrent, ItemStack itemCursor) {
            this.action = action;
            this.itemCurrent = itemCurrent;
            this.itemCursor = itemCursor;
        }
    }
}

