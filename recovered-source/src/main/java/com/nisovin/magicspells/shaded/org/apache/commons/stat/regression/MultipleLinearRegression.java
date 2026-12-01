/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.regression;

public interface MultipleLinearRegression {
    public double[] estimateRegressionParameters();

    public double[][] estimateRegressionParametersVariance();

    public double[] estimateResiduals();

    public double estimateRegressandVariance();

    public double[] estimateRegressionParametersStandardErrors();
}

