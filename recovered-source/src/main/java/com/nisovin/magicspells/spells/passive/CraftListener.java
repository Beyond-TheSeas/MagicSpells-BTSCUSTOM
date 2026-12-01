/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.inventory.CraftItemEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;

public class CraftListener
extends PassiveListener {
    private final Set<ItemStack> items = new HashSet<ItemStack>();

    @Override
    public void initialize(String var) {
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String itemString : var.split(",")) {
            ItemStack item;
            MagicItem magicItem = MagicItems.getMagicItemFromString(itemString.trim());
            if (magicItem == null || (item = magicItem.getItemStack()) == null) continue;
            this.items.add(item);
        }
    }

    @EventHandler
    @OverridePriority
    public void onCraft(CraftItemEvent event) {
        ItemStack item = event.getCurrentItem();
        if (item == null || item.getType().equals((Object)Material.AIR)) {
            return;
        }
        Player player = (Player)event.getWhoClicked();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (this.items.isEmpty()) {
            if (!this.isCancelStateOk(event.isCancelled())) {
                return;
            }
            boolean casted = this.passiveSpell.activate((LivingEntity)player);
            if (this.cancelDefaultAction(casted)) {
                event.setCancelled(true);
            }
            return;
        }
        if (!this.items.contains(item)) {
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

