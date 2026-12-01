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
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;

public class LookingAtBlockCondition
extends Condition {
    private Material blockType;
    private int dist = 4;

    @Override
    public boolean initialize(String var) {
        try {
            String[] split = var.split(",");
            this.blockType = Util.getMaterial(split[0]);
            if (this.blockType == null || !this.blockType.isBlock()) {
                return false;
            }
            if (split.length > 1) {
                this.dist = Integer.parseInt(split[1]);
            }
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        Block block = BlockUtils.getTargetBlock(null, target, this.dist);
        return this.blockType.equals((Object)block.getType());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

