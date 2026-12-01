/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim;

import com.nisovin.magicspells.shaded.org.apache.commons.optim.ConvergenceChecker;
import com.nisovin.magicspells.shaded.org.apache.commons.util.Incrementor;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface OptimizationProblem<PAIR> {
    public Incrementor getEvaluationCounter();

    public Incrementor getIterationCounter();

    public ConvergenceChecker<PAIR> getConvergenceChecker();
}

