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

public class ReceivingRedstoneCondition
extends OperatorCondition {
    private int level = 0;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.level = Integer.parseInt(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.signal(livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.signal(target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.signal(location);
    }

    private boolean signal(Location location) {
        if (this.equals) {
            return location.getBlock().getBlockPower() == this.level;
        }
        if (this.moreThan) {
            return location.getBlock().getBlockPower() > this.level;
        }
        if (this.lessThan) {
            return location.getBlock().getBlockPower() < this.level;
        }
        return false;
    }
}

