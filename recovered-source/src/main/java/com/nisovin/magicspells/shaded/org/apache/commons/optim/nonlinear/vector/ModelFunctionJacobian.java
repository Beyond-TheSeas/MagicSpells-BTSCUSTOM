/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateMatrixFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.OptimizationData;

@Deprecated
public class ModelFunctionJacobian
implements OptimizationData {
    private final MultivariateMatrixFunction jacobian;

    public ModelFunctionJacobian(MultivariateMatrixFunction j) {
        this.jacobian = j;
    }

    public MultivariateMatrixFunction getModelFunctionJacobian() {
        return this.jacobian;
    }
}

