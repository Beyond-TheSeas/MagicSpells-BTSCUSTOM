/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.distribution;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooLargeException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.OutOfRangeException;

public interface RealDistribution {
    public double probability(double var1);

    public double density(double var1);

    public double cumulativeProbability(double var1);

    @Deprecated
    public double cumulativeProbability(double var1, double var3) throws NumberIsTooLargeException;

    public double inverseCumulativeProbability(double var1) throws OutOfRangeException;

    public double getNumericalMean();

    public double getNumericalVariance();

    public double getSupportLowerBound();

    public double getSupportUpperBound();

    @Deprecated
    public boolean isSupportLowerBoundInclusive();

    @Deprecated
    public boolean isSupportUpperBoundInclusive();

    public boolean isSupportConnected();

    public void reseedRandomGenerator(long var1);

    public double sample();

    public double[] sample(int var1);
}

