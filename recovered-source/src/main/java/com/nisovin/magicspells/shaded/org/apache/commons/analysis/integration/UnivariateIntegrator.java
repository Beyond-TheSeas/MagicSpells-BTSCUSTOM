/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.integration;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.TooManyEvaluationsException;

public interface UnivariateIntegrator {
    public double getRelativeAccuracy();

    public double getAbsoluteAccuracy();

    public int getMinimalIterationCount();

    public int getMaximalIterationCount();

    public double integrate(int var1, UnivariateFunction var2, double var3, double var5) throws TooManyEvaluationsException, MaxCountExceededException, MathIllegalArgumentException, NullArgumentException;

    public int getEvaluations();

    public int getIterations();
}

