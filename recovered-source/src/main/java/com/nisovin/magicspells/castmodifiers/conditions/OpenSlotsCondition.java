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

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.InventoryUtil;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class OpenSlotsCondition
extends OperatorCondition {
    private int slots;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.slots = Integer.parseInt(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.openSlots(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.openSlots(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean openSlots(LivingEntity livingEntity) {
        int c = 0;
        ItemStack[] inv = livingEntity instanceof Player ? ((Player)livingEntity).getInventory().getContents() : InventoryUtil.getEquipmentItems(livingEntity.getEquipment());
        if (inv == null) {
            return false;
        }
        for (ItemStack itemStack : inv) {
            if (itemStack != null) continue;
            ++c;
        }
        if (this.equals) {
            return c == this.slots;
        }
        if (this.moreThan) {
            return c > this.slots;
        }
        if (this.lessThan) {
            return c < this.slots;
        }
        return false;
    }
}

