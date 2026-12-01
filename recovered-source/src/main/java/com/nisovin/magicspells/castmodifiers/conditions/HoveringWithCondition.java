/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class HoveringWithCondition
extends Condition {
    private MagicItemData itemData;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            return false;
        }
        MagicItem magicItem = MagicItems.getMagicItemFromString(var);
        if (magicItem == null) {
            return false;
        }
        ItemStack itemStack = magicItem.getItemStack();
        if (itemStack == null) {
            return false;
        }
        this.itemData = magicItem.getMagicItemData();
        return this.itemData != null;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        Player player = (Player)livingEntity;
        ItemStack itemStack = player.getOpenInventory().getCursor();
        if (itemStack == null) {
            return false;
        }
        MagicItemData magicItemData = MagicItems.getMagicItemDataFromItemStack(itemStack);
        if (magicItemData == null) {
            return false;
        }
        return magicItemData.equals(this.itemData);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

