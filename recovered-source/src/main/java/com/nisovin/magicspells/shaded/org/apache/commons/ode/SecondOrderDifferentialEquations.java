/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

public interface SecondOrderDifferentialEquations {
    public int getDimension();

    public void computeSecondDerivatives(double var1, double[] var3, double[] var4, double[] var5);
}

