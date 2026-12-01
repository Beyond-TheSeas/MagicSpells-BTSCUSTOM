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
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class VariableCondition
extends OperatorCondition {
    private static final Pattern VARIABLE_NAME_PATTERN = Pattern.compile("[0-9a-zA-Z_]+");
    private String variable;
    private String variableCompared;
    private double value = 0.0;

    @Override
    public boolean initialize(String var) {
        Matcher matcher = VARIABLE_NAME_PATTERN.matcher(var);
        if (!matcher.find()) {
            return false;
        }
        String variableName = matcher.group();
        String number = var.substring(variableName.length());
        super.initialize(number);
        this.variable = variableName;
        try {
            this.value = Double.parseDouble(number.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            this.variableCompared = number.substring(1);
            if (MagicSpells.getVariableManager().getVariable(this.variableCompared) != null) {
                return true;
            }
            this.variableCompared = null;
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.variableType(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.variableType(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.variableType(livingEntity);
    }

    private boolean variable(Player player, double v) {
        if (this.equals) {
            return MagicSpells.getVariableManager().getValue(this.variable, player) == v;
        }
        if (this.moreThan) {
            return MagicSpells.getVariableManager().getValue(this.variable, player) > v;
        }
        if (this.lessThan) {
            return MagicSpells.getVariableManager().getValue(this.variable, player) < v;
        }
        return false;
    }

    private boolean variableType(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        if (this.variableCompared != null) {
            return this.variable((Player)livingEntity, MagicSpells.getVariableManager().getValue(this.variableCompared, (Player)livingEntity));
        }
        return this.variable((Player)livingEntity, this.value);
    }
}

