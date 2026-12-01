/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.MultivariateDifferentiableVectorFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.BaseMultivariateVectorMultiStartOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.MultivariateDifferentiableVectorOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomVectorGenerator;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public class MultivariateDifferentiableVectorMultiStartOptimizer
extends BaseMultivariateVectorMultiStartOptimizer<MultivariateDifferentiableVectorFunction>
implements MultivariateDifferentiableVectorOptimizer {
    public MultivariateDifferentiableVectorMultiStartOptimizer(MultivariateDifferentiableVectorOptimizer optimizer, int starts, RandomVectorGenerator generator) {
        super(optimizer, starts, generator);
    }
}

