/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalStateException;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.ODEIntegrator;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.SecondOrderDifferentialEquations;

public interface SecondOrderIntegrator
extends ODEIntegrator {
    public void integrate(SecondOrderDifferentialEquations var1, double var2, double[] var4, double[] var5, double var6, double[] var8, double[] var9) throws MathIllegalStateException, MathIllegalArgumentException;
}

