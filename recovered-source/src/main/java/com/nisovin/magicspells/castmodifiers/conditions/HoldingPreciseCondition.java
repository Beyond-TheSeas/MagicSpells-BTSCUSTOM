/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class HoldingPreciseCondition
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
        ItemStack item = livingEntity.getEquipment().getItemInMainHand();
        return this.check(item);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        EntityEquipment equip = target.getEquipment();
        return equip != null && this.check(equip.getItemInMainHand());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean check(ItemStack item) {
        MagicItemData data = MagicItems.getMagicItemDataFromItemStack(item);
        if (data == null) {
            return false;
        }
        return data.equals(this.itemData);
    }
}

