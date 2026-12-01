/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateVectorFunction;

@Deprecated
public interface DifferentiableMultivariateFunction
extends MultivariateFunction {
    public MultivariateFunction partialDerivative(int var1);

    public MultivariateVectorFunction gradient();
}

