/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.optimization.ConvergenceChecker;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public interface BaseOptimizer<PAIR> {
    public int getMaxEvaluations();

    public int getEvaluations();

    public ConvergenceChecker<PAIR> getConvergenceChecker();
}

