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

public class MoonPhaseCondition
extends Condition {
    private String phaseName = "";

    @Override
    public boolean initialize(String var) {
        this.phaseName = var.toLowerCase();
        return true;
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
        long time = location.getWorld().getFullTime();
        int phase = (int)(time / 24000L % 8L);
        if (phase == 0 && this.phaseName.equals("full")) {
            return true;
        }
        if (phase == 4 && this.phaseName.equals("new")) {
            return true;
        }
        if ((phase == 1 || phase == 2 || phase == 3) && this.phaseName.equals("waning")) {
            return true;
        }
        if ((phase == 5 || phase == 6 || phase == 7) && this.phaseName.equals("waxing")) {
            return true;
        }
        if (phase == 1 && this.phaseName.equals("waning_gibbous")) {
            return true;
        }
        if (phase == 2 && this.phaseName.equals("last_quarter")) {
            return true;
        }
        if (phase == 3 && this.phaseName.equals("waning_crescent")) {
            return true;
        }
        if (phase == 5 && this.phaseName.equals("waxing_crescent")) {
            return true;
        }
        if (phase == 6 && this.phaseName.equals("first_quarter")) {
            return true;
        }
        return phase == 7 && this.phaseName.equals("waxing_gibbous");
    }
}

