/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathArrays;

public interface UnivariateStatistic
extends MathArrays.Function {
    public double evaluate(double[] var1) throws MathIllegalArgumentException;

    public double evaluate(double[] var1, int var2, int var3) throws MathIllegalArgumentException;

    public UnivariateStatistic copy();
}

