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
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class MoneyCondition
extends OperatorCondition {
    private float money;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.money = Float.parseFloat(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.money(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.money(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean money(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        if (this.equals) {
            return MagicSpells.getMoneyHandler().checkMoney((Player)livingEntity) == (double)this.money;
        }
        if (this.moreThan) {
            return MagicSpells.getMoneyHandler().checkMoney((Player)livingEntity) > (double)this.money;
        }
        if (this.lessThan) {
            return MagicSpells.getMoneyHandler().checkMoney((Player)livingEntity) < (double)this.money;
        }
        return false;
    }
}

