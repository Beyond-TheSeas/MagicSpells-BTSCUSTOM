/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.interpolation;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.interpolation.UnivariateInterpolator;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.polynomials.PolynomialFunctionLagrangeForm;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NonMonotonicSequenceException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooSmallException;
import java.io.Serializable;

public class NevilleInterpolator
implements UnivariateInterpolator,
Serializable {
    static final long serialVersionUID = 3003707660147873733L;

    public PolynomialFunctionLagrangeForm interpolate(double[] x, double[] y) throws DimensionMismatchException, NumberIsTooSmallException, NonMonotonicSequenceException {
        return new PolynomialFunctionLagrangeForm(x, y);
    }
}

