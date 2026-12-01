/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateMatrixFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateVectorFunction;

@Deprecated
public interface DifferentiableMultivariateVectorFunction
extends MultivariateVectorFunction {
    public MultivariateMatrixFunction jacobian();
}

