/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.variables.Variable;

public abstract class MetaVariable
extends Variable {
    public MetaVariable() {
        this.permanent = false;
        this.expBar = false;
        this.bossBarTitle = null;
        this.objective = null;
        this.minValue = Double.MIN_VALUE;
    }

    @Override
    protected void init() {
        this.permanent = false;
    }

    @Override
    public void set(String player, double amount) {
    }

    @Override
    public void reset(String player) {
    }
}

