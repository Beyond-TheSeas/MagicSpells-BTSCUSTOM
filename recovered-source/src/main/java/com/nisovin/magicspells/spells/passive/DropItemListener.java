/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerDropItemEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public class DropItemListener
extends PassiveListener {
    private final Set<MagicItemData> items = new HashSet<MagicItemData>();

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String s : split = var.split("\\|")) {
            s = s.trim();
            MagicItem magicItem = MagicItems.getMagicItemFromString(s);
            MagicItemData itemData = null;
            if (magicItem != null) {
                itemData = magicItem.getMagicItemData();
            }
            if (itemData == null) continue;
            this.items.add(itemData);
        }
    }

    @EventHandler
    @OverridePriority
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();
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
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item);
        if (itemData == null) {
            return;
        }
        if (!this.contains(itemData)) {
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

    private boolean contains(MagicItemData itemData) {
        for (MagicItemData data : this.items) {
            if (!data.equals(itemData)) continue;
            return true;
        }
        return false;
    }
}

