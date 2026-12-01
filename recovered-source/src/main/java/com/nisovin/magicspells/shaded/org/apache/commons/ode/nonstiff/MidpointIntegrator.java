/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff;

import com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff.MidpointStepInterpolator;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff.RungeKuttaIntegrator;

public class MidpointIntegrator
extends RungeKuttaIntegrator {
    private static final double[] STATIC_C = new double[]{0.5};
    private static final double[][] STATIC_A = new double[][]{{0.5}};
    private static final double[] STATIC_B = new double[]{0.0, 1.0};

    public MidpointIntegrator(double step) {
        super("midpoint", STATIC_C, STATIC_A, STATIC_B, new MidpointStepInterpolator(), step);
    }
}

