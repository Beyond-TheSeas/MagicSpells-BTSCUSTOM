/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.optimization.OptimizationData;

@Deprecated
public class InitialGuess
implements OptimizationData {
    private final double[] init;

    public InitialGuess(double[] startPoint) {
        this.init = (double[])startPoint.clone();
    }

    public double[] getInitialGuess() {
        return (double[])this.init.clone();
    }
}

