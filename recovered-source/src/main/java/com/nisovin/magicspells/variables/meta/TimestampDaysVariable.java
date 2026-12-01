/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import java.time.Instant;

public class TimestampDaysVariable
extends MetaVariable {
    @Override
    public double getValue(String player) {
        Instant instant = Instant.now();
        long mins = instant.getEpochSecond();
        return Math.floor((double)mins / 60.0 / 60.0 / 24.0);
    }
}

