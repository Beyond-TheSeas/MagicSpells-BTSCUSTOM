/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class DisplayNameCondition
extends Condition {
    private String displayName;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            return false;
        }
        this.displayName = Util.colorize(var);
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        if (!(target instanceof Player)) {
            return false;
        }
        return ((Player)target).getDisplayName().equalsIgnoreCase(this.displayName);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

