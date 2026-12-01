/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

public class WearingInSlotCondition
extends Condition {
    private int slot = -1;
    private Material material;

    @Override
    public boolean initialize(String var) {
        try {
            String[] data = var.split("=");
            String s = data[0].toLowerCase();
            if (s.startsWith("helm") || s.startsWith("hat") || s.startsWith("head")) {
                this.slot = 0;
            } else if (s.startsWith("chest") || s.startsWith("tunic")) {
                this.slot = 1;
            } else if (s.startsWith("leg") || s.startsWith("pant")) {
                this.slot = 2;
            } else if (s.startsWith("boot") || s.startsWith("shoe") || s.startsWith("feet")) {
                this.slot = 3;
            }
            if (this.slot == -1) {
                return false;
            }
            if (!(data[1].equals("0") || data[1].equals("air") || data[1].equals("empty"))) {
                this.material = Util.getMaterial(data[1]);
                return this.material != null;
            }
            this.material = null;
            return true;
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        ItemStack item = target.getEquipment().getArmorContents()[this.slot];
        if (this.material == null && (item == null || BlockUtils.isAir(item.getType()))) {
            return true;
        }
        return this.material != null && item != null && this.material == item.getType();
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

