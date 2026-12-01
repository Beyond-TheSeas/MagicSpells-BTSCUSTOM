/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.function;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.DifferentiableUnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.FunctionUtils;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.DerivativeStructure;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.differentiation.UnivariateDifferentiableFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class Power
implements UnivariateDifferentiableFunction,
DifferentiableUnivariateFunction {
    private final double p;

    public Power(double p) {
        this.p = p;
    }

    public double value(double x) {
        return FastMath.pow(x, this.p);
    }

    @Deprecated
    public UnivariateFunction derivative() {
        return FunctionUtils.toDifferentiableUnivariateFunction(this).derivative();
    }

    public DerivativeStructure value(DerivativeStructure t) {
        return t.pow(this.p);
    }
}

