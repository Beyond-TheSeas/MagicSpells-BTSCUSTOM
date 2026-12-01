/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.regression;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NoDataException;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.regression.ModelSpecificationException;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.regression.RegressionResults;

public interface UpdatingMultipleLinearRegression {
    public boolean hasIntercept();

    public long getN();

    public void addObservation(double[] var1, double var2) throws ModelSpecificationException;

    public void addObservations(double[][] var1, double[] var2) throws ModelSpecificationException;

    public void clear();

    public RegressionResults regress() throws ModelSpecificationException, NoDataException;

    public RegressionResults regress(int[] var1) throws ModelSpecificationException, MathIllegalArgumentException;
}

