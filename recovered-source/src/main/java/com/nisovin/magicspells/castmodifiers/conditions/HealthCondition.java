/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class HealthCondition
extends OperatorCondition {
    private int health = 0;
    private boolean percent = false;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        String number = var.substring(1);
        try {
            if (number.endsWith("%")) {
                this.percent = true;
                number = number.replace("%", "");
            }
            this.health = Integer.parseInt(number);
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.health(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.health(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean health(LivingEntity livingEntity) {
        double hp = livingEntity.getHealth();
        double percentHp = hp / Util.getMaxHealth(livingEntity) * 100.0;
        if (this.equals) {
            if (this.percent) {
                return percentHp == (double)this.health;
            }
            return hp == (double)this.health;
        }
        if (this.moreThan) {
            if (this.percent) {
                return percentHp > (double)this.health;
            }
            return hp > (double)this.health;
        }
        if (this.lessThan) {
            if (this.percent) {
                return percentHp < (double)this.health;
            }
            return hp < (double)this.health;
        }
        return false;
    }
}

