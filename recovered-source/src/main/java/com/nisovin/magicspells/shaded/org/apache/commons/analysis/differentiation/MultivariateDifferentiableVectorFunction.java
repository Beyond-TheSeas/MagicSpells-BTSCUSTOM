/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateVectorFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.DerivativeStructure;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;

public interface MultivariateDifferentiableVectorFunction
extends MultivariateVectorFunction {
    public DerivativeStructure[] value(DerivativeStructure[] var1) throws MathIllegalArgumentException;
}

