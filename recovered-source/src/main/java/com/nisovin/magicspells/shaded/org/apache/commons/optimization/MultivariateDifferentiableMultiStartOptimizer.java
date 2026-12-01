/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.MultivariateDifferentiableFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.BaseMultivariateMultiStartOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.MultivariateDifferentiableOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomVectorGenerator;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public class MultivariateDifferentiableMultiStartOptimizer
extends BaseMultivariateMultiStartOptimizer<MultivariateDifferentiableFunction>
implements MultivariateDifferentiableOptimizer {
    public MultivariateDifferentiableMultiStartOptimizer(MultivariateDifferentiableOptimizer optimizer, int starts, RandomVectorGenerator generator) {
        super(optimizer, starts, generator);
    }
}

