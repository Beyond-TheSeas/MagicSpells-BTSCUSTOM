/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff;

import com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff.EulerStepInterpolator;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff.RungeKuttaIntegrator;

public class EulerIntegrator
extends RungeKuttaIntegrator {
    private static final double[] STATIC_C = new double[0];
    private static final double[][] STATIC_A = new double[0][];
    private static final double[] STATIC_B = new double[]{1.0};

    public EulerIntegrator(double step) {
        super("Euler", STATIC_C, STATIC_A, STATIC_B, new EulerStepInterpolator(), step);
    }
}

