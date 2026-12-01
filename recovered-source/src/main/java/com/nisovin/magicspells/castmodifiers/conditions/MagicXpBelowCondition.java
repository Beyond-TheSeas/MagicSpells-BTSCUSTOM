/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.handlers.MagicXpHandler;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class MagicXpBelowCondition
extends Condition {
    private static MagicXpHandler handler;
    private String[] school;
    private int[] amount;

    @Override
    public boolean initialize(String var) {
        try {
            handler = MagicSpells.getMagicXpHandler();
            if (handler == null) {
                return false;
            }
            String[] vars = var.split(",");
            this.school = new String[vars.length];
            this.amount = new int[vars.length];
            for (int i = 0; i < vars.length; ++i) {
                String[] split = vars[i].split(":");
                this.school[i] = split[0];
                this.amount[i] = Integer.parseInt(split[1]);
            }
            return true;
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        if (!(target instanceof Player)) {
            return false;
        }
        for (int i = 0; i < this.school.length; ++i) {
            if (handler.getXp((Player)target, this.school[i]) <= this.amount[i]) continue;
            return false;
        }
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

