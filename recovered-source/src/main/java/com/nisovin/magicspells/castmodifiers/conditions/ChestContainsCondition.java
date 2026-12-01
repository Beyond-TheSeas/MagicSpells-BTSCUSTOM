/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.block.Chest
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicLocation;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

public class ChestContainsCondition
extends Condition {
    private MagicLocation location;
    private MagicItemData itemData;

    @Override
    public boolean initialize(String var) {
        try {
            String[] vars = var.split(",");
            this.location = new MagicLocation(vars[0], Integer.parseInt(vars[1]), Integer.parseInt(vars[2]), Integer.parseInt(vars[3]));
            MagicItem magicItem = MagicItems.getMagicItemFromString(vars[4]);
            if (magicItem == null) {
                return false;
            }
            this.itemData = magicItem.getMagicItemData();
            return this.itemData != null;
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.checkChest();
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.checkChest();
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.checkChest();
    }

    private boolean checkChest() {
        ItemStack[] items;
        Block block = this.location.getLocation().getBlock();
        if (!BlockUtils.isChest(block)) {
            return false;
        }
        Chest chest = (Chest)block.getState();
        for (ItemStack item : items = chest.getInventory().getContents()) {
            MagicItemData data = MagicItems.getMagicItemDataFromItemStack(item);
            if (data == null || !data.equals(this.itemData)) continue;
            return true;
        }
        return false;
    }
}

