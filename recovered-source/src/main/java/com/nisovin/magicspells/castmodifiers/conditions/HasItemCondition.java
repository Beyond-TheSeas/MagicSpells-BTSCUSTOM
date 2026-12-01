/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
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
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.InventoryUtil;
import com.nisovin.magicspells.util.Util;
import java.util.Objects;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class HasItemCondition
extends Condition {
    private Material material;
    private short data;
    private String name;
    private boolean checkData;
    private boolean checkName;

    @Override
    public boolean initialize(String var) {
        try {
            if (var.contains("|")) {
                String[] subvardata = var.split("\\|");
                var = subvardata[0];
                this.name = Util.colorize(subvardata[1]).replace("__", " ");
                if (this.name.isEmpty()) {
                    this.name = null;
                }
                this.checkName = true;
            } else {
                this.name = null;
                this.checkName = false;
            }
            if (var.contains(":")) {
                String[] vardata = var.split(":");
                this.material = Material.matchMaterial((String)vardata[0]);
                if (vardata[1].equals("*")) {
                    this.data = 0;
                    this.checkData = false;
                } else {
                    this.data = Short.parseShort(vardata[1]);
                    this.checkData = true;
                }
            } else {
                this.material = Material.matchMaterial((String)var);
                this.checkData = false;
            }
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
        if (this.checkData || this.checkName) {
            for (ItemStack item : inventory.getContents()) {
                if (item == null) continue;
                String thisname = null;
                try {
                    if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                        thisname = item.getItemMeta().getDisplayName();
                    }
                }
                catch (Exception e) {
                    DebugHandler.debugGeneral(e);
                }
                if (item.getType() != this.material || this.checkData && item.getDurability() != this.data || this.checkName && !Objects.equals(thisname, this.name)) continue;
                return true;
            }
            return false;
        }
        return inventory.contains(this.material);
    }

    private boolean check(EntityEquipment entityEquipment) {
        if (entityEquipment == null) {
            return false;
        }
        ItemStack[] items = InventoryUtil.getEquipmentItems(entityEquipment);
        if (this.checkData || this.checkName) {
            for (ItemStack item : items) {
                if (item == null) continue;
                String name = null;
                try {
                    if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                        name = item.getItemMeta().getDisplayName();
                    }
                }
                catch (Exception e) {
                    DebugHandler.debugGeneral(e);
                }
                if (item.getType() != this.material || this.checkData && item.getDurability() != this.data || this.checkName && !Objects.equals(name, name)) continue;
                return true;
            }
            return false;
        }
        for (ItemStack i : items) {
            if (i == null) continue;
            return i.getType() == this.material;
        }
        return false;
    }
}

