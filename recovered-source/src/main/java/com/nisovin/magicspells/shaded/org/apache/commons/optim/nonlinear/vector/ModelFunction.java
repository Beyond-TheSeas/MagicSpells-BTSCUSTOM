/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateVectorFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.OptimizationData;

@Deprecated
public class ModelFunction
implements OptimizationData {
    private final MultivariateVectorFunction model;

    public ModelFunction(MultivariateVectorFunction m) {
        this.model = m;
    }

    public MultivariateVectorFunction getModelFunction() {
        return this.model;
    }
}

