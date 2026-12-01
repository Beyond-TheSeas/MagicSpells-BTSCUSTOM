/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateMatrixFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.DerivativeStructure;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;

public interface UnivariateDifferentiableMatrixFunction
extends UnivariateMatrixFunction {
    public DerivativeStructure[][] value(DerivativeStructure var1) throws MathIllegalArgumentException;
}

