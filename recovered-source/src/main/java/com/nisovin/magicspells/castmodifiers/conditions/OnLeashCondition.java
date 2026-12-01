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

public class OnLeashCondition
extends Condition {
    @Override
    public boolean initialize(String var) {
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return livingEntity.isLeashed();
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return target.isLeashed();
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

