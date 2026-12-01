/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class ChanceCondition
extends Condition {
    private int chance;
    private Random random;

    @Override
    public boolean initialize(String var) {
        this.random = new Random();
        try {
            this.chance = Integer.parseInt(var);
            return this.chance >= 1 && this.chance <= 100;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.random.nextInt(100) < this.chance;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.check(livingEntity);
    }
}

