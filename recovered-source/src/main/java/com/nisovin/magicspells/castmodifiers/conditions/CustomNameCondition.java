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

public class CustomNameCondition
extends Condition {
    private String name;
    private boolean isVar;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            return false;
        }
        this.name = Util.colorize(var);
        if (this.name.contains("%var:") || this.name.contains("%playervar")) {
            this.isVar = true;
        }
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.checkName(livingEntity, target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean checkName(LivingEntity livingEntity, LivingEntity target) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        String checkedName = this.name;
        checkedName = this.isVar ? Util.doVarReplacementAndColorize((Player)livingEntity, checkedName) : checkedName.replace("__", " ");
        String targetName = target.getCustomName();
        return targetName != null && !targetName.isEmpty() && checkedName.equalsIgnoreCase(targetName);
    }
}

