/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class NameCondition
extends Condition {
    private String name;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            return false;
        }
        this.name = Util.colorize(var);
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return target.getName().equalsIgnoreCase(this.name);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

