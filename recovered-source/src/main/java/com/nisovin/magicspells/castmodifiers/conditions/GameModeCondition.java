/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.GameMode
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class GameModeCondition
extends Condition {
    private GameMode mode;

    @Override
    public boolean initialize(String var) {
        try {
            this.mode = GameMode.valueOf((String)var.toUpperCase());
            return true;
        }
        catch (IllegalArgumentException e) {
            this.mode = null;
            DebugHandler.debugIllegalArgumentException(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.gameMode(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.gameMode(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean gameMode(LivingEntity livingEntity) {
        if (this.mode == null) {
            return false;
        }
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        return ((Player)livingEntity).getGameMode() == this.mode;
    }
}

