/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class AngleCondition
extends OperatorCondition {
    private double angle;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.angle = Double.parseDouble(var.substring(1));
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
        Vector dir = livingEntity.getLocation().toVector().subtract(target.getLocation().toVector());
        Vector facing = target.getLocation().getDirection();
        double degrees = FastMath.round(FastMath.toDegrees(FastMath.abs(dir.angle(facing))));
        return this.checkAngle(degrees);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean checkAngle(double degrees) {
        if (this.equals) {
            return degrees == this.angle;
        }
        if (this.moreThan) {
            return degrees > this.angle;
        }
        if (this.lessThan) {
            return degrees < this.angle;
        }
        return false;
    }
}

