/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.random;

import com.nisovin.magicspells.shaded.org.apache.commons.random.MersenneTwister;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomGenerator;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomVectorGenerator;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class UnitSphereRandomVectorGenerator
implements RandomVectorGenerator {
    private final RandomGenerator rand;
    private final int dimension;

    public UnitSphereRandomVectorGenerator(int dimension, RandomGenerator rand) {
        this.dimension = dimension;
        this.rand = rand;
    }

    public UnitSphereRandomVectorGenerator(int dimension) {
        this(dimension, new MersenneTwister());
    }

    public double[] nextVector() {
        double[] v = new double[this.dimension];
        double normSq = 0.0;
        for (int i = 0; i < this.dimension; ++i) {
            double comp;
            v[i] = comp = this.rand.nextGaussian();
            normSq += comp * comp;
        }
        double f = 1.0 / FastMath.sqrt(normSq);
        int i = 0;
        while (i < this.dimension) {
            int n = i++;
            v[n] = v[n] * f;
        }
        return v;
    }
}

