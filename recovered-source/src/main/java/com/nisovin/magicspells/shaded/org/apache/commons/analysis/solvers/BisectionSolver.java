/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.AbstractUnivariateSolver;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.UnivariateSolverUtils;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.TooManyEvaluationsException;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class BisectionSolver
extends AbstractUnivariateSolver {
    private static final double DEFAULT_ABSOLUTE_ACCURACY = 1.0E-6;

    public BisectionSolver() {
        this(1.0E-6);
    }

    public BisectionSolver(double absoluteAccuracy) {
        super(absoluteAccuracy);
    }

    public BisectionSolver(double relativeAccuracy, double absoluteAccuracy) {
        super(relativeAccuracy, absoluteAccuracy);
    }

    protected double doSolve() throws TooManyEvaluationsException {
        double m;
        double min = this.getMin();
        double max = this.getMax();
        this.verifyInterval(min, max);
        double absoluteAccuracy = this.getAbsoluteAccuracy();
        do {
            m = UnivariateSolverUtils.midpoint(min, max);
            double fmin = this.computeObjectiveValue(min);
            double fm = this.computeObjectiveValue(m);
            if (fm * fmin > 0.0) {
                min = m;
                continue;
            }
            max = m;
        } while (!(FastMath.abs(max - min) <= absoluteAccuracy));
        m = UnivariateSolverUtils.midpoint(min, max);
        return m;
    }
}

