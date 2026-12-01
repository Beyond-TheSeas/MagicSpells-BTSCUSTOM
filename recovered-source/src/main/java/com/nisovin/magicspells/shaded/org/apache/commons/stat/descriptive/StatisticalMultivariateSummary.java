/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive;

import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealMatrix;

public interface StatisticalMultivariateSummary {
    public int getDimension();

    public double[] getMean();

    public RealMatrix getCovariance();

    public double[] getStandardDeviation();

    public double[] getMax();

    public double[] getMin();

    public long getN();

    public double[] getGeometricMean();

    public double[] getSum();

    public double[] getSumSq();

    public double[] getSumLog();
}

