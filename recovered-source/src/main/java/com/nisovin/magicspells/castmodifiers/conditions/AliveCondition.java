/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class AliveCondition
extends OperatorCondition {
    private int time;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.time = Integer.parseInt(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.alive(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.alive(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean alive(LivingEntity target) {
        if (!(target instanceof Player)) {
            return false;
        }
        if (this.equals) {
            return MagicSpells.getLifeLengthTracker().getCurrentLifeLength((Player)target) == this.time;
        }
        if (this.moreThan) {
            return MagicSpells.getLifeLengthTracker().getCurrentLifeLength((Player)target) > this.time;
        }
        if (this.lessThan) {
            return MagicSpells.getLifeLengthTracker().getCurrentLifeLength((Player)target) < this.time;
        }
        return false;
    }
}

