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

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import com.nisovin.magicspells.handlers.DebugHandler;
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

public class HasItemAmountCondition
extends OperatorCondition {
    private MagicItemData itemData;
    private ItemStack item;
    private int amount;

    @Override
    public boolean initialize(String var) {
        String[] args2 = var.split(";");
        if (args2.length < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.amount = Integer.parseInt(args2[0].substring(1));
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
        try {
            MagicItem magicItem = MagicItems.getMagicItemFromString(args2[1]);
            if (magicItem == null) {
                return false;
            }
            this.item = magicItem.getItemStack();
            if (this.item == null) {
                return false;
            }
            this.itemData = magicItem.getMagicItemData();
            if (this.itemData == null) {
                return false;
            }
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return false;
        }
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
        if (targetState instanceof InventoryHolder) {
            return this.check(((InventoryHolder)targetState).getInventory());
        }
        return false;
    }

    private boolean check(Inventory inventory) {
        int c = 0;
        for (ItemStack i : inventory.getContents()) {
            if (!this.isSimilar(i)) continue;
            c += i.getAmount();
        }
        if (this.equals) {
            return c == this.amount;
        }
        if (this.moreThan) {
            return c > this.amount;
        }
        if (this.lessThan) {
            return c < this.amount;
        }
        return false;
    }

    private boolean check(EntityEquipment entityEquipment) {
        int c = 0;
        for (ItemStack i : InventoryUtil.getEquipmentItems(entityEquipment)) {
            if (!this.isSimilar(i)) continue;
            c += i.getAmount();
        }
        if (this.equals) {
            return c == this.amount;
        }
        if (this.moreThan) {
            return c > this.amount;
        }
        if (this.lessThan) {
            return c < this.amount;
        }
        return false;
    }

    private boolean isSimilar(ItemStack item) {
        if (item == null) {
            return false;
        }
        MagicItemData magicItemData = MagicItems.getMagicItemDataFromItemStack(item);
        if (magicItemData == null) {
            return false;
        }
        return magicItemData.equals(this.itemData);
    }
}

