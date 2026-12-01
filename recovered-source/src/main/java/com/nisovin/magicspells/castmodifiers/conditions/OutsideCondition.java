/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class OutsideCondition
extends Condition {
    @Override
    public boolean initialize(String var) {
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return (double)livingEntity.getWorld().getHighestBlockYAt(livingEntity.getLocation()) <= livingEntity.getEyeLocation().getY();
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return (double)target.getWorld().getHighestBlockYAt(target.getLocation()) <= target.getEyeLocation().getY();
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return (double)location.getWorld().getHighestBlockYAt(location) <= location.getY();
    }
}

