/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.Parameterizable;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.UnknownParameterException;

public interface ParameterJacobianProvider
extends Parameterizable {
    public void computeParameterJacobian(double var1, double[] var3, double[] var4, String var5, double[] var6) throws DimensionMismatchException, MaxCountExceededException, UnknownParameterException;
}

