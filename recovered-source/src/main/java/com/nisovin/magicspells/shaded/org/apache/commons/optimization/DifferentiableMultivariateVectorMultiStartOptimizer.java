/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.DifferentiableMultivariateVectorFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.BaseMultivariateVectorMultiStartOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.DifferentiableMultivariateVectorOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomVectorGenerator;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public class DifferentiableMultivariateVectorMultiStartOptimizer
extends BaseMultivariateVectorMultiStartOptimizer<DifferentiableMultivariateVectorFunction>
implements DifferentiableMultivariateVectorOptimizer {
    public DifferentiableMultivariateVectorMultiStartOptimizer(DifferentiableMultivariateVectorOptimizer optimizer, int starts, RandomVectorGenerator generator) {
        super(optimizer, starts, generator);
    }
}

