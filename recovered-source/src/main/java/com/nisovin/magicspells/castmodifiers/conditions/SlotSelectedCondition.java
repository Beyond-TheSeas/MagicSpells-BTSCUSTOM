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
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class SlotSelectedCondition
extends OperatorCondition {
    private int slot;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.length() < 2) {
            return false;
        }
        if (!super.initialize(var)) {
            return false;
        }
        try {
            this.slot = Integer.parseInt(var.substring(1));
            return this.slot >= 0 && this.slot <= 8;
        }
        catch (NumberFormatException nfe) {
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        int theirSlot = ((Player)livingEntity).getInventory().getHeldItemSlot();
        if (this.equals) {
            return theirSlot == this.slot;
        }
        if (this.moreThan) {
            return theirSlot > this.slot;
        }
        if (this.lessThan) {
            return theirSlot < this.slot;
        }
        return false;
    }

    @Override
    public boolean check(LivingEntity caster, LivingEntity target) {
        return this.check(target);
    }

    @Override
    public boolean check(LivingEntity caster, Location location) {
        return false;
    }
}

