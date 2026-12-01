/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.function;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.DifferentiableUnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.DerivativeStructure;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.UnivariateDifferentiableFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.function.Cosh;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class Sinh
implements UnivariateDifferentiableFunction,
DifferentiableUnivariateFunction {
    public double value(double x) {
        return FastMath.sinh(x);
    }

    @Deprecated
    public DifferentiableUnivariateFunction derivative() {
        return new Cosh();
    }

    public DerivativeStructure value(DerivativeStructure t) {
        return t.sinh();
    }
}

