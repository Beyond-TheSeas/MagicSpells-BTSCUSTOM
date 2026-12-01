/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import com.nisovin.magicspells.util.RegexUtil;
import java.util.Random;
import java.util.function.BinaryOperator;
import java.util.regex.Pattern;
import org.bukkit.entity.Player;

public class VariableMod {
    private static final Pattern OPERATION_MATCHER = Pattern.compile("^[=+*/^%?]");
    private VariableOwner variableOwner = VariableOwner.CASTER;
    private String modifyingVariableName = null;
    private double constantModifier;
    private boolean negate = false;
    private final String value;
    private final Operation op;

    public VariableMod(String data) {
        this.op = Operation.fromPrefix(data);
        data = OPERATION_MATCHER.matcher(data).replaceFirst("");
        if (data.startsWith("-")) {
            data = data.substring(1);
            this.negate = true;
        }
        this.value = data;
        if (RegexUtil.matches(RegexUtil.DOUBLE_PATTERN, data)) {
            this.constantModifier = Double.parseDouble(data);
        } else {
            String varName = data;
            if (data.contains(":")) {
                String[] dataSplits = data.split(":");
                if (dataSplits[0].equalsIgnoreCase("target")) {
                    this.variableOwner = VariableOwner.TARGET;
                }
                varName = dataSplits[1];
            }
            this.modifyingVariableName = varName;
        }
    }

    public double getValue(Player caster, Player target) {
        int negationFactor;
        int n = negationFactor = this.negate ? -1 : 1;
        if (this.modifyingVariableName != null) {
            Player variableHolder = this.variableOwner == VariableOwner.CASTER ? caster : target;
            return MagicSpells.getVariableManager().getValue(this.modifyingVariableName, variableHolder) * (double)negationFactor;
        }
        return this.constantModifier * (double)negationFactor;
    }

    public double getValue(Player caster, Player target, double baseValue) {
        double secondValue = this.getValue(caster, target);
        return this.getOperation().applyTo(baseValue, secondValue);
    }

    public String getStringValue(Player caster, Player target) {
        String ret = MagicSpells.doTargetedVariableReplacements(caster, target, this.value);
        return MagicSpells.doVariableReplacements(caster, ret);
    }

    public String getValue() {
        return this.value;
    }

    public boolean isConstantValue() {
        return this.modifyingVariableName == null;
    }

    public Operation getOperation() {
        return this.op;
    }

    public VariableOwner getVariableOwner() {
        return this.variableOwner;
    }

    public static enum Operation {
        SET((a, b) -> b),
        ADD(Double::sum),
        MULTIPLY((a, b) -> a * b),
        DIVIDE((a, b) -> a / b),
        MODULO((a, b) -> a % b),
        POWER(FastMath::pow),
        RANDOM((a, b) -> new Random().nextDouble() * b);

        private final BinaryOperator<Double> operator;

        private Operation(BinaryOperator<Double> operator) {
            this.operator = operator;
        }

        public double applyTo(double arg1, double arg2) {
            return (Double)this.operator.apply(arg1, arg2);
        }

        static Operation fromPrefix(String s) {
            char c = s.charAt(0);
            switch (c) {
                case '=': {
                    return SET;
                }
                case '*': {
                    return MULTIPLY;
                }
                case '/': {
                    return DIVIDE;
                }
                case '^': {
                    return POWER;
                }
                case '%': {
                    return MODULO;
                }
                case '?': {
                    return RANDOM;
                }
            }
            return ADD;
        }
    }

    public static enum VariableOwner {
        CASTER,
        TARGET;

    }
}

