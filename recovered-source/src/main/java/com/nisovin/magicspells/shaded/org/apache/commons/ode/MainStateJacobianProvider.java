/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FirstOrderDifferentialEquations;

public interface MainStateJacobianProvider
extends FirstOrderDifferentialEquations {
    public void computeMainStateJacobian(double var1, double[] var3, double[] var4, double[][] var5) throws MaxCountExceededException, DimensionMismatchException;
}

