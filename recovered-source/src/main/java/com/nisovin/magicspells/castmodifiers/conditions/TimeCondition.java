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

public class TimeCondition
extends Condition {
    private int start;
    private int end;

    @Override
    public boolean initialize(String var) {
        try {
            String[] vardata = var.split("-");
            this.start = Integer.parseInt(vardata[0]);
            this.end = Integer.parseInt(vardata[1]);
            return true;
        }
        catch (Exception e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(target, target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        long time = location.getWorld().getTime();
        if (this.end >= this.start) {
            return (long)this.start <= time && time <= (long)this.end;
        }
        return time >= (long)this.start || time <= (long)this.end;
    }
}

