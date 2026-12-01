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

public class LightLevelCondition
extends OperatorCondition {
    private byte level = 0;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.level = Byte.parseByte(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.lightLevel(livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.lightLevel(target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.lightLevel(location);
    }

    private boolean lightLevel(Location location) {
        if (this.equals) {
            return location.getBlock().getLightLevel() == this.level;
        }
        if (this.moreThan) {
            return location.getBlock().getLightLevel() > this.level;
        }
        if (this.lessThan) {
            return location.getBlock().getLightLevel() < this.level;
        }
        return false;
    }
}

