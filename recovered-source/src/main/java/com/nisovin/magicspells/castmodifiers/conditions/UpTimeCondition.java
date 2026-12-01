/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class UpTimeCondition
extends Condition {
    private static final long startTime = System.currentTimeMillis();
    private int ms;

    @Override
    public boolean initialize(String var) {
        try {
            this.ms = Integer.parseInt(var) * 1000;
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return System.currentTimeMillis() > startTime + (long)this.ms;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return System.currentTimeMillis() > startTime + (long)this.ms;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return System.currentTimeMillis() > startTime + (long)this.ms;
    }
}

