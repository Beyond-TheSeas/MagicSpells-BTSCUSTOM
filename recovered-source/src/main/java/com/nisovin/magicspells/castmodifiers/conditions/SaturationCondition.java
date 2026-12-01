/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class SaturationCondition
extends OperatorCondition {
    private float saturation;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.saturation = Float.parseFloat(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.saturation(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.saturation(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean saturation(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        if (this.equals) {
            return ((Player)livingEntity).getSaturation() == this.saturation;
        }
        if (this.moreThan) {
            return ((Player)livingEntity).getSaturation() > this.saturation;
        }
        if (this.lessThan) {
            return ((Player)livingEntity).getSaturation() < this.saturation;
        }
        return false;
    }
}

