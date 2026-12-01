/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.distribution;

import com.nisovin.magicspells.shaded.org.apache.commons.distribution.MultivariateRealDistribution;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotStrictlyPositiveException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomGenerator;

public abstract class AbstractMultivariateRealDistribution
implements MultivariateRealDistribution {
    protected final RandomGenerator random;
    private final int dimension;

    protected AbstractMultivariateRealDistribution(RandomGenerator rng, int n) {
        this.random = rng;
        this.dimension = n;
    }

    public void reseedRandomGenerator(long seed) {
        this.random.setSeed(seed);
    }

    public int getDimension() {
        return this.dimension;
    }

    public abstract double[] sample();

    public double[][] sample(int sampleSize) {
        if (sampleSize <= 0) {
            throw new NotStrictlyPositiveException((Localizable)LocalizedFormats.NUMBER_OF_SAMPLES, sampleSize);
        }
        double[][] out = new double[sampleSize][this.dimension];
        for (int i = 0; i < sampleSize; ++i) {
            out[i] = this.sample();
        }
        return out;
    }
}

