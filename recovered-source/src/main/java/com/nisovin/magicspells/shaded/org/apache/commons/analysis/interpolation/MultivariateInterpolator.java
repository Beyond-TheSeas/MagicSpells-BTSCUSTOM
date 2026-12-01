/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.interpolation;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NoDataException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;

public interface MultivariateInterpolator {
    public MultivariateFunction interpolate(double[][] var1, double[] var2) throws MathIllegalArgumentException, DimensionMismatchException, NoDataException, NullArgumentException;
}

