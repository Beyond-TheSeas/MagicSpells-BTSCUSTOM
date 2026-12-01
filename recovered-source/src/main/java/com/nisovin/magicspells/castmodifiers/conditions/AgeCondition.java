/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Ageable
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import org.bukkit.Location;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.LivingEntity;

public class AgeCondition
extends Condition {
    private boolean passBaby = false;
    private boolean passAdult = false;

    @Override
    public boolean initialize(String var) {
        if (var != null) {
            if (var.equalsIgnoreCase("baby")) {
                this.passBaby = true;
                return true;
            }
            if (var.equalsIgnoreCase("adult")) {
                this.passAdult = true;
                return true;
            }
        }
        this.passBaby = true;
        this.passAdult = true;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        this.check(livingEntity, livingEntity);
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        if (target instanceof Ageable) {
            boolean adult = ((Ageable)target).isAdult();
            return adult ? this.passAdult : this.passBaby;
        }
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

