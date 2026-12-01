/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryHolder
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.InventoryUtil;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class HasItemPreciseCondition
extends Condition {
    private MagicItemData itemData = null;

    @Override
    public boolean initialize(String var) {
        MagicItem magicItem = MagicItems.getMagicItemFromString(var.trim());
        if (magicItem == null) {
            return false;
        }
        this.itemData = magicItem.getMagicItemData();
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        if (target == null) {
            return false;
        }
        if (target instanceof InventoryHolder) {
            return this.check(((InventoryHolder)target).getInventory());
        }
        return this.check(target.getEquipment());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        Block target = location.getBlock();
        if (target == null) {
            return false;
        }
        BlockState targetState = target.getState();
        if (targetState == null) {
            return false;
        }
        return targetState instanceof InventoryHolder && this.check(((InventoryHolder)targetState).getInventory());
    }

    private boolean check(Inventory inventory) {
        if (inventory == null) {
            return false;
        }
        boolean found = false;
        for (ItemStack itemStack : inventory.getContents()) {
            MagicItemData data = MagicItems.getMagicItemDataFromItemStack(itemStack);
            if (data == null || !data.equals(this.itemData)) continue;
            found = true;
        }
        return found;
    }

    private boolean check(EntityEquipment entityEquipment) {
        if (entityEquipment == null) {
            return false;
        }
        boolean found = false;
        for (ItemStack itemStack : InventoryUtil.getEquipmentItems(entityEquipment)) {
            MagicItemData data = MagicItems.getMagicItemDataFromItemStack(itemStack);
            if (data == null || !data.equals(this.itemData)) continue;
            found = true;
        }
        return found;
    }
}

