/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.distribution;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotStrictlyPositiveException;

public interface MultivariateRealDistribution {
    public double density(double[] var1);

    public void reseedRandomGenerator(long var1);

    public int getDimension();

    public double[] sample();

    public double[][] sample(int var1) throws NotStrictlyPositiveException;
}

