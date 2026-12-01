/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityPickupItemEvent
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
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.inventory.ItemStack;

public class PickupItemListener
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
    public void onPickup(EntityPickupItemEvent event) {
        LivingEntity entity = event.getEntity();
        if (!this.hasSpell(entity)) {
            return;
        }
        if (!this.canTrigger(entity)) {
            return;
        }
        if (this.items.isEmpty()) {
            if (!this.isCancelStateOk(event.isCancelled())) {
                return;
            }
            boolean casted = this.passiveSpell.activate(entity);
            if (!this.cancelDefaultAction(casted)) {
                return;
            }
            event.setCancelled(true);
            return;
        }
        ItemStack item = event.getItem().getItemStack();
        if (item == null) {
            return;
        }
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item);
        if (!this.items.contains(itemData)) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate(entity);
        if (!this.cancelDefaultAction(casted)) {
            return;
        }
        event.setCancelled(true);
    }
}

