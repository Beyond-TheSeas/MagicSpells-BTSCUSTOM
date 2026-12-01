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

public class DistanceCondition
extends OperatorCondition {
    private double distanceSq;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.distanceSq = Double.parseDouble(var.substring(1));
            this.distanceSq *= this.distanceSq;
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.distance(livingEntity.getLocation(), target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.distance(livingEntity.getLocation(), location);
    }

    private boolean distance(Location from, Location to) {
        if (from == null || to == null) {
            return false;
        }
        if (!from.getWorld().equals(to.getWorld())) {
            return false;
        }
        if (this.equals) {
            return from.distanceSquared(to) == this.distanceSq;
        }
        if (this.moreThan) {
            return from.distanceSquared(to) > this.distanceSq;
        }
        if (this.lessThan) {
            return from.distanceSquared(to) < this.distanceSq;
        }
        return false;
    }
}

