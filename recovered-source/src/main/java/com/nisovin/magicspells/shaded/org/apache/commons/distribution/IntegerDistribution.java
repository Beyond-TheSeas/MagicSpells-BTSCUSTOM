/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.distribution;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooLargeException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.OutOfRangeException;

public interface IntegerDistribution {
    public double probability(int var1);

    public double cumulativeProbability(int var1);

    public double cumulativeProbability(int var1, int var2) throws NumberIsTooLargeException;

    public int inverseCumulativeProbability(double var1) throws OutOfRangeException;

    public double getNumericalMean();

    public double getNumericalVariance();

    public int getSupportLowerBound();

    public int getSupportUpperBound();

    public boolean isSupportConnected();

    public void reseedRandomGenerator(long var1);

    public int sample();

    public int[] sample(int var1);
}

