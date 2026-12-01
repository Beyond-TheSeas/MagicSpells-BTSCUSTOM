/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.random;

import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomGenerator;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomGeneratorFactory;
import java.util.Random;

public class JDKRandomGenerator
extends Random
implements RandomGenerator {
    private static final long serialVersionUID = -7745277476784028798L;

    public JDKRandomGenerator() {
    }

    public JDKRandomGenerator(int seed) {
        this.setSeed(seed);
    }

    public void setSeed(int seed) {
        this.setSeed((long)seed);
    }

    public void setSeed(int[] seed) {
        this.setSeed(RandomGeneratorFactory.convertToLong(seed));
    }
}

