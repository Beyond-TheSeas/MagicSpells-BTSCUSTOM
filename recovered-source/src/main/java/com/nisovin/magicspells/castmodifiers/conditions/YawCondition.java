/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class YawCondition
extends OperatorCondition {
    private float yaw;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 1) {
            return false;
        }
        super.initialize(var);
        try {
            this.yaw = Float.parseFloat(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.yaw(livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.yaw(target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.yaw(location);
    }

    private boolean yaw(Location location) {
        if (this.equals) {
            return location.getYaw() == this.yaw;
        }
        if (this.moreThan) {
            return location.getYaw() > this.yaw;
        }
        if (this.lessThan) {
            return location.getYaw() < this.yaw;
        }
        return false;
    }
}

