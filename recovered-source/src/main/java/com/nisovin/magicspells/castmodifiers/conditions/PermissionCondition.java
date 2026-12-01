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

public class PermissionCondition
extends Condition {
    private String perm;

    @Override
    public boolean initialize(String var) {
        this.perm = var;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return livingEntity.hasPermission(this.perm);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return target.hasPermission(this.perm);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

