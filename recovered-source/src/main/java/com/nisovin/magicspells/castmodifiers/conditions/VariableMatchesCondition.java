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
import java.util.Objects;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class VariableMatchesCondition
extends Condition {
    private String variable;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            return false;
        }
        this.variable = var;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        return Objects.equals(MagicSpells.getVariableManager().getStringValue(this.variable, (Player)livingEntity), MagicSpells.getVariableManager().getStringValue(this.variable, (String)null));
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        if (!(target instanceof Player)) {
            return false;
        }
        return Objects.equals(MagicSpells.getVariableManager().getStringValue(this.variable, (Player)livingEntity), MagicSpells.getVariableManager().getStringValue(this.variable, target.getName()));
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.check(livingEntity);
    }
}

