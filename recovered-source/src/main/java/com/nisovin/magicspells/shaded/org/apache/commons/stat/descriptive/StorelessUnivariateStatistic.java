/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.UnivariateStatistic;

public interface StorelessUnivariateStatistic
extends UnivariateStatistic {
    public void increment(double var1);

    public void incrementAll(double[] var1) throws MathIllegalArgumentException;

    public void incrementAll(double[] var1, int var2, int var3) throws MathIllegalArgumentException;

    public double getResult();

    public long getN();

    public void clear();

    public StorelessUnivariateStatistic copy();
}

