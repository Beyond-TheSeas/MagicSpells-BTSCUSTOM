/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.DerivativeStructure;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;

public interface MultivariateDifferentiableFunction
extends MultivariateFunction {
    public DerivativeStructure value(DerivativeStructure[] var1) throws MathIllegalArgumentException;
}

