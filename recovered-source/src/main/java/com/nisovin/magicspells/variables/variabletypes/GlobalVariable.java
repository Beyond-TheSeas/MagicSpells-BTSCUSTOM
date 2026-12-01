/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.variables.Variable;

public class GlobalVariable
extends Variable {
    private double value = 0.0;

    @Override
    protected void init() {
        this.value = this.defaultValue;
    }

    @Override
    public void set(String player, double amount) {
        if (amount > this.maxValue) {
            amount = this.maxValue;
        } else if (amount < this.minValue) {
            amount = this.minValue;
        }
        this.value = amount;
    }

    @Override
    public double getValue(String player) {
        return this.value;
    }

    @Override
    public void reset(String player) {
        this.value = this.defaultValue;
    }
}

