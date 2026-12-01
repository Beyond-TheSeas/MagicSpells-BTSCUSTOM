/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import com.nisovin.magicspells.MagicSpells;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class AbsorptionCondition
extends OperatorCondition {
    private float health = 0.0f;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.health = Float.parseFloat(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.absorption(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.absorption(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean absorption(LivingEntity target) {
        if (this.equals) {
            return MagicSpells.getVolatileCodeHandler().getAbsorptionHearts(target) == (double)this.health;
        }
        if (this.moreThan) {
            return MagicSpells.getVolatileCodeHandler().getAbsorptionHearts(target) > (double)this.health;
        }
        if (this.lessThan) {
            return MagicSpells.getVolatileCodeHandler().getAbsorptionHearts(target) < (double)this.health;
        }
        return false;
    }
}

