/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class PlayerCountCondition
extends OperatorCondition {
    private int count;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.count = Integer.parseInt(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.playerCount();
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.playerCount();
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.playerCount();
    }

    private boolean playerCount() {
        if (this.equals) {
            return Bukkit.getServer().getOnlinePlayers().size() == this.count;
        }
        if (this.moreThan) {
            return Bukkit.getServer().getOnlinePlayers().size() > this.count;
        }
        if (this.lessThan) {
            return Bukkit.getServer().getOnlinePlayers().size() < this.count;
        }
        return false;
    }
}

