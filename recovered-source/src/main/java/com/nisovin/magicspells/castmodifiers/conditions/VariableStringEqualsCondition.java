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
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class VariableStringEqualsCondition
extends Condition {
    private String variable;
    private String value;

    @Override
    public boolean initialize(String var) {
        String[] split = var.split(":", 2);
        if (split.length != 2) {
            return false;
        }
        this.variable = split[0];
        this.value = split[1];
        if (this.variable.isEmpty()) {
            MagicSpells.error("No variable stated for comparison within this modifier!");
            return false;
        }
        if (this.value.equals("null")) {
            this.value = "";
        }
        return true;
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
        return MagicSpells.getVariableManager().getStringValue(this.variable, (Player)target).equals(this.value);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.check(livingEntity, livingEntity);
    }
}

