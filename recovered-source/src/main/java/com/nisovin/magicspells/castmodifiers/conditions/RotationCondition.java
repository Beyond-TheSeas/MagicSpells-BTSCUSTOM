/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import com.nisovin.magicspells.handlers.DebugHandler;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class RotationCondition
extends OperatorCondition {
    private float rotation;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.rotation = Float.parseFloat(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.rotation(livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.rotation(target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.rotation(location);
    }

    private boolean rotation(Location location) {
        float yaw = location.getYaw();
        if (yaw < 0.0f) {
            yaw += 360.0f;
        }
        if (this.equals) {
            return yaw == this.rotation;
        }
        if (this.moreThan) {
            return yaw > this.rotation;
        }
        if (this.lessThan) {
            return yaw < this.rotation;
        }
        return false;
    }
}

