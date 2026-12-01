/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.DerivativeStructure;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;

public interface UnivariateDifferentiableFunction
extends UnivariateFunction {
    public DerivativeStructure value(DerivativeStructure var1) throws DimensionMismatchException;
}

