/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.optimization.OptimizationData;

@Deprecated
public class Target
implements OptimizationData {
    private final double[] target;

    public Target(double[] observations) {
        this.target = (double[])observations.clone();
    }

    public double[] getTarget() {
        return (double[])this.target.clone();
    }
}

