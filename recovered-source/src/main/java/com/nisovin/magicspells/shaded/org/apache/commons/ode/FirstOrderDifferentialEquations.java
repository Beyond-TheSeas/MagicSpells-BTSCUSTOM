/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;

public interface FirstOrderDifferentialEquations {
    public int getDimension();

    public void computeDerivatives(double var1, double[] var3, double[] var4) throws MaxCountExceededException, DimensionMismatchException;
}

