/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers;

import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.RealFieldUnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.AllowedSolution;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface BracketedRealFieldUnivariateSolver<T extends RealFieldElement<T>> {
    public int getMaxEvaluations();

    public int getEvaluations();

    public T getAbsoluteAccuracy();

    public T getRelativeAccuracy();

    public T getFunctionValueAccuracy();

    public T solve(int var1, RealFieldUnivariateFunction<T> var2, T var3, T var4, AllowedSolution var5);

    public T solve(int var1, RealFieldUnivariateFunction<T> var2, T var3, T var4, T var5, AllowedSolution var6);
}

