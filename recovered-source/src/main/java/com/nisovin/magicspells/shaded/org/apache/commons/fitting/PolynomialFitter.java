/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.fitting;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.polynomials.PolynomialFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.fitting.CurveFitter;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector.MultivariateVectorOptimizer;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public class PolynomialFitter
extends CurveFitter<PolynomialFunction.Parametric> {
    public PolynomialFitter(MultivariateVectorOptimizer optimizer) {
        super(optimizer);
    }

    @Override
    public double[] fit(int maxEval, double[] guess) {
        return this.fit(maxEval, new PolynomialFunction.Parametric(), guess);
    }

    public double[] fit(double[] guess) {
        return this.fit(new PolynomialFunction.Parametric(), guess);
    }
}

