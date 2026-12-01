/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.function.Constant;
import com.nisovin.magicspells.shaded.org.apache.commons.distribution.RealDistribution;
import com.nisovin.magicspells.shaded.org.apache.commons.distribution.UniformRealDistribution;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.FeatureInitializer;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomGenerator;

public class FeatureInitializerFactory {
    private FeatureInitializerFactory() {
    }

    public static FeatureInitializer uniform(RandomGenerator rng, double min, double max) {
        return FeatureInitializerFactory.randomize(new UniformRealDistribution(rng, min, max), FeatureInitializerFactory.function(new Constant(0.0), 0.0, 0.0));
    }

    public static FeatureInitializer uniform(double min, double max) {
        return FeatureInitializerFactory.randomize(new UniformRealDistribution(min, max), FeatureInitializerFactory.function(new Constant(0.0), 0.0, 0.0));
    }

    public static FeatureInitializer function(final UnivariateFunction f, final double init, final double inc) {
        return new FeatureInitializer(){
            private double arg;
            {
                this.arg = init;
            }

            public double value() {
                double result = f.value(this.arg);
                this.arg += inc;
                return result;
            }
        };
    }

    public static FeatureInitializer randomize(final RealDistribution random, final FeatureInitializer orig) {
        return new FeatureInitializer(){

            public double value() {
                return orig.value() + random.sample();
            }
        };
    }
}

