/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.DifferentiableMultivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.BaseMultivariateMultiStartOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.DifferentiableMultivariateOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.random.RandomVectorGenerator;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public class DifferentiableMultivariateMultiStartOptimizer
extends BaseMultivariateMultiStartOptimizer<DifferentiableMultivariateFunction>
implements DifferentiableMultivariateOptimizer {
    public DifferentiableMultivariateMultiStartOptimizer(DifferentiableMultivariateOptimizer optimizer, int starts, RandomVectorGenerator generator) {
        super(optimizer, starts, generator);
    }
}

