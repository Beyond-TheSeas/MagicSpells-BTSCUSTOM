/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;

public interface WeightedEvaluation {
    public double evaluate(double[] var1, double[] var2) throws MathIllegalArgumentException;

    public double evaluate(double[] var1, double[] var2, int var3, int var4) throws MathIllegalArgumentException;
}

