/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.AllowedSolution;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.BaseUnivariateSolver;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface BracketedUnivariateSolver<FUNC extends UnivariateFunction>
extends BaseUnivariateSolver<FUNC> {
    public double solve(int var1, FUNC var2, double var3, double var5, AllowedSolution var7);

    public double solve(int var1, FUNC var2, double var3, double var5, double var7, AllowedSolution var9);
}

