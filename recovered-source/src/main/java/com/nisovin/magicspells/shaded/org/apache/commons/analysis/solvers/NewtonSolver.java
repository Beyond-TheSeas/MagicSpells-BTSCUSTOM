/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.DifferentiableUnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.AbstractDifferentiableUnivariateSolver;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.UnivariateSolverUtils;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.TooManyEvaluationsException;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

@Deprecated
public class NewtonSolver
extends AbstractDifferentiableUnivariateSolver {
    private static final double DEFAULT_ABSOLUTE_ACCURACY = 1.0E-6;

    public NewtonSolver() {
        this(1.0E-6);
    }

    public NewtonSolver(double absoluteAccuracy) {
        super(absoluteAccuracy);
    }

    public double solve(int maxEval, DifferentiableUnivariateFunction f, double min, double max) throws TooManyEvaluationsException {
        return super.solve(maxEval, f, UnivariateSolverUtils.midpoint(min, max));
    }

    protected double doSolve() throws TooManyEvaluationsException {
        double startValue = this.getStartValue();
        double absoluteAccuracy = this.getAbsoluteAccuracy();
        double x0 = startValue;
        double x1;
        while (!(FastMath.abs((x1 = x0 - this.computeObjectiveValue(x0) / this.computeDerivativeObjectiveValue(x0)) - x0) <= absoluteAccuracy)) {
            x0 = x1;
        }
        return x1;
    }
}

