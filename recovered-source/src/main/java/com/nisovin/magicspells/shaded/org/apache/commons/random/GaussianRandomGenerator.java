/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.random;

import com.nisovin.magicspells.shaded.org.apache.commons.random.NormalizedRandomGenerator;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomGenerator;

public class GaussianRandomGenerator
implements NormalizedRandomGenerator {
    private final RandomGenerator generator;

    public GaussianRandomGenerator(RandomGenerator generator) {
        this.generator = generator;
    }

    public double nextNormalizedDouble() {
        return this.generator.nextGaussian();
    }
}

