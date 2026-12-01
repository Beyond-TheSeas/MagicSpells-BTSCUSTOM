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

public class FacingCondition
extends Condition {
    private String direction;

    @Override
    public boolean initialize(String var) {
        this.direction = var;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.getDirection(livingEntity.getLocation()).equals(this.direction);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.getDirection(target.getLocation()).equals(this.direction);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.getDirection(location).equals(this.direction);
    }

    private String getDirection(Location loc) {
        float y = loc.getYaw();
        if (y < 0.0f) {
            y += 360.0f;
        }
        if ((y %= 360.0f) <= 45.0f || y >= 315.0f) {
            return "south";
        }
        if (y >= 45.0f && y <= 135.0f) {
            return "west";
        }
        if (y >= 135.0f && y <= 225.0f) {
            return "north";
        }
        return "east";
    }
}

