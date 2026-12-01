/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.PlayerNameUtils;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class PlayerOnlineCondition
extends Condition {
    private String name;

    @Override
    public boolean initialize(String var) {
        this.name = var;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return PlayerNameUtils.getPlayerExact(this.name) != null;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.check(livingEntity);
    }
}

