/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;

public class OnBlockCondition
extends Condition {
    private Set<Material> materials;
    private Material material;

    @Override
    public boolean initialize(String var) {
        if (var.contains(",")) {
            String[] split;
            this.materials = new HashSet<Material>();
            for (String s : split = var.split(",")) {
                Material mat = Util.getMaterial(s);
                if (mat == null) {
                    return false;
                }
                if (!mat.isBlock()) {
                    return false;
                }
                this.materials.add(mat);
            }
            return true;
        }
        this.material = Util.getMaterial(var);
        return this.material != null && this.material.isBlock();
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        Block block = target.getLocation().subtract(0.0, 1.0, 0.0).getBlock();
        if (this.material != null) {
            return this.material.equals((Object)block.getType());
        }
        return this.materials.contains(block.getType());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

