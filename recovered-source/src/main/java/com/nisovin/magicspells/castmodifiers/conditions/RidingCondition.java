/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

public class RidingCondition
extends Condition {
    private EntityType entityType;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            return true;
        }
        this.entityType = Util.getEntityType(var);
        return this.entityType != null;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        Entity vehicle = target.getVehicle();
        if (vehicle == null) {
            return false;
        }
        return this.entityType == null || vehicle.getType() == this.entityType;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

