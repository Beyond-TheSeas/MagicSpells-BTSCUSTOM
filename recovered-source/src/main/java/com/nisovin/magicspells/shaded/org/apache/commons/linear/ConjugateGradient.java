/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.ExceptionContext;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.DefaultIterativeLinearSolverEvent;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.NonPositiveDefiniteOperatorException;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.NonSquareOperatorException;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.PreconditionedIterativeLinearSolver;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealLinearOperator;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealVector;
import com.nisovin.magicspells.shaded.org.apache.commons.util.IterationManager;

public class ConjugateGradient
extends PreconditionedIterativeLinearSolver {
    public static final String OPERATOR = "operator";
    public static final String VECTOR = "vector";
    private boolean check;
    private final double delta;

    public ConjugateGradient(int maxIterations, double delta, boolean check) {
        super(maxIterations);
        this.delta = delta;
        this.check = check;
    }

    public ConjugateGradient(IterationManager manager, double delta, boolean check) throws NullArgumentException {
        super(manager);
        this.delta = delta;
        this.check = check;
    }

    public final boolean getCheck() {
        return this.check;
    }

    public RealVector solveInPlace(RealLinearOperator a, RealLinearOperator m, RealVector b, RealVector x0) throws NullArgumentException, NonPositiveDefiniteOperatorException, NonSquareOperatorException, DimensionMismatchException, MaxCountExceededException {
        ConjugateGradient.checkParameters(a, m, b, x0);
        IterationManager manager = this.getIterationManager();
        manager.resetIterationCount();
        double rmax = this.delta * b.getNorm();
        RealVector bro = RealVector.unmodifiableRealVector(b);
        manager.incrementIterationCount();
        RealVector x = x0;
        RealVector xro = RealVector.unmodifiableRealVector(x);
        RealVector p = x.copy();
        RealVector q = a.operate(p);
        RealVector r = b.combine(1.0, -1.0, q);
        RealVector rro = RealVector.unmodifiableRealVector(r);
        double rnorm = r.getNorm();
        RealVector z = m == null ? r : null;
        DefaultIterativeLinearSolverEvent evt = new DefaultIterativeLinearSolverEvent(this, manager.getIterations(), xro, bro, rro, rnorm);
        manager.fireInitializationEvent(evt);
        if (rnorm <= rmax) {
            manager.fireTerminationEvent(evt);
            return x;
        }
        double rhoPrev = 0.0;
        do {
            manager.incrementIterationCount();
            evt = new DefaultIterativeLinearSolverEvent(this, manager.getIterations(), xro, bro, rro, rnorm);
            manager.fireIterationStartedEvent(evt);
            if (m != null) {
                z = m.operate(r);
            }
            double rhoNext = r.dotProduct(z);
            if (this.check && rhoNext <= 0.0) {
                NonPositiveDefiniteOperatorException e = new NonPositiveDefiniteOperatorException();
                ExceptionContext context = e.getContext();
                context.setValue(OPERATOR, m);
                context.setValue(VECTOR, r);
                throw e;
            }
            if (manager.getIterations() == 2) {
                p.setSubVector(0, z);
            } else {
                p.combineToSelf(rhoNext / rhoPrev, 1.0, z);
            }
            q = a.operate(p);
            double pq = p.dotProduct(q);
            if (this.check && pq <= 0.0) {
                NonPositiveDefiniteOperatorException e = new NonPositiveDefiniteOperatorException();
                ExceptionContext context = e.getContext();
                context.setValue(OPERATOR, a);
                context.setValue(VECTOR, p);
                throw e;
            }
            double alpha = rhoNext / pq;
            x.combineToSelf(1.0, alpha, p);
            r.combineToSelf(1.0, -alpha, q);
            rhoPrev = rhoNext;
            rnorm = r.getNorm();
            evt = new DefaultIterativeLinearSolverEvent(this, manager.getIterations(), xro, bro, rro, rnorm);
            manager.fireIterationPerformedEvent(evt);
        } while (!(rnorm <= rmax));
        manager.fireTerminationEvent(evt);
        return x;
    }
}

