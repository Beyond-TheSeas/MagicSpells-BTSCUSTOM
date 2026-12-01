/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;

public class OnFireCondition
extends Condition {
    @Override
    public boolean initialize(String var) {
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return livingEntity.getFireTicks() > 0;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return target.getFireTicks() > 0;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return location.getBlock().getType() == Material.FIRE || location.getBlock().getRelative(BlockFace.UP).getType() == Material.FIRE;
    }
}

