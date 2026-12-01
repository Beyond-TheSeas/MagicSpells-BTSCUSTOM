/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.Util;
import java.util.Objects;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class WearingCondition
extends Condition {
    private Material[] ids;
    private short[] datas;
    private String[] names;
    private boolean[] checkName;
    private boolean[] checkData;

    @Override
    public boolean initialize(String var) {
        try {
            String[] vardata = var.split(",");
            this.ids = new Material[vardata.length];
            this.datas = new short[vardata.length];
            this.checkData = new boolean[vardata.length];
            this.names = new String[vardata.length];
            this.checkName = new boolean[vardata.length];
            for (int i = 0; i < vardata.length; ++i) {
                String[] subvardata;
                if (vardata[i].contains("|")) {
                    subvardata = vardata[i].split("\\|");
                    vardata[i] = subvardata[0];
                    this.names[i] = Util.colorize(subvardata[1]).replace("__", " ");
                    if (this.names[i].isEmpty()) {
                        this.names[i] = null;
                    }
                    this.checkName[i] = true;
                } else {
                    this.names[i] = null;
                    this.checkName[i] = false;
                }
                if (vardata[i].contains(":")) {
                    subvardata = vardata[i].split(":");
                    this.ids[i] = Material.matchMaterial((String)subvardata[0]);
                    if (subvardata[1].equals("*")) {
                        this.datas[i] = 0;
                        this.checkData[i] = false;
                        continue;
                    }
                    this.datas[i] = Short.parseShort(subvardata[1]);
                    this.checkData[i] = true;
                    continue;
                }
                this.ids[i] = Material.matchMaterial((String)vardata[i]);
                this.datas[i] = 0;
                this.checkData[i] = false;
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
        EntityEquipment equip = target.getEquipment();
        if (equip == null) {
            return false;
        }
        if (this.check(equip.getHelmet())) {
            return true;
        }
        if (this.check(equip.getChestplate())) {
            return true;
        }
        if (this.check(equip.getLeggings())) {
            return true;
        }
        return this.check(equip.getBoots());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean check(ItemStack item) {
        if (item == null) {
            return false;
        }
        Material type = item.getType();
        short durability = item.getDurability();
        String name = null;
        try {
            if (item.hasItemMeta() && item.getItemMeta().hasDisplayName()) {
                name = item.getItemMeta().getDisplayName();
            }
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
        }
        for (int i = 0; i < this.ids.length; ++i) {
            if (this.ids[i] != type || this.checkData[i] && this.datas[i] != durability || this.checkName[i] && !Objects.equals(this.names[i], name)) continue;
            return true;
        }
        return false;
    }
}

