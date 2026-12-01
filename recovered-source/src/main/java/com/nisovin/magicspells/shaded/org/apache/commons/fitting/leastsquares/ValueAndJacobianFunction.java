/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.fitting.leastsquares;

import com.nisovin.magicspells.shaded.org.apache.commons.fitting.leastsquares.MultivariateJacobianFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealMatrix;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealVector;

public interface ValueAndJacobianFunction
extends MultivariateJacobianFunction {
    public RealVector computeValue(double[] var1);

    public RealMatrix computeJacobian(double[] var1);
}

