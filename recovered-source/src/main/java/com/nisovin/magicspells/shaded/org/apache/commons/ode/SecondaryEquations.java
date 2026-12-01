/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;

public interface SecondaryEquations {
    public int getDimension();

    public void computeDerivatives(double var1, double[] var3, double[] var4, double[] var5, double[] var6) throws MaxCountExceededException, DimensionMismatchException;
}

