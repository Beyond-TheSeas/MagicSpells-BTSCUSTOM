/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.random;

import com.nisovin.magicspells.shaded.org.apache.commons.random.NormalizedRandomGenerator;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomGenerator;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class UniformRandomGenerator
implements NormalizedRandomGenerator {
    private static final double SQRT3 = FastMath.sqrt(3.0);
    private final RandomGenerator generator;

    public UniformRandomGenerator(RandomGenerator generator) {
        this.generator = generator;
    }

    public double nextNormalizedDouble() {
        return SQRT3 * (2.0 * this.generator.nextDouble() - 1.0);
    }
}

