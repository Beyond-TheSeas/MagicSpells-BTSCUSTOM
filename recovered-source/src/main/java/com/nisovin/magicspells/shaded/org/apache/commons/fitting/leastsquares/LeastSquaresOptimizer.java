/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.fitting.leastsquares;

import com.nisovin.magicspells.shaded.org.apache.commons.fitting.leastsquares.LeastSquaresProblem;

public interface LeastSquaresOptimizer {
    public Optimum optimize(LeastSquaresProblem var1);

    public static interface Optimum
    extends LeastSquaresProblem.Evaluation {
        public int getEvaluations();

        public int getIterations();
    }
}

