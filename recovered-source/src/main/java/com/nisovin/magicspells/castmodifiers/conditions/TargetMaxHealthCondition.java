/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class TargetMaxHealthCondition
extends OperatorCondition {
    private double health;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.health = Double.parseDouble(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.maxHealth(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean maxHealth(LivingEntity livingEntity) {
        if (this.equals) {
            return Util.getMaxHealth(livingEntity) == this.health;
        }
        if (this.moreThan) {
            return Util.getMaxHealth(livingEntity) > this.health;
        }
        if (this.lessThan) {
            return Util.getMaxHealth(livingEntity) < this.health;
        }
        return false;
    }
}

