/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathUnsupportedOperationException;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealVector;
import com.nisovin.magicspells.shaded.org.apache.commons.util.IterationEvent;

public abstract class IterativeLinearSolverEvent
extends IterationEvent {
    private static final long serialVersionUID = 20120129L;

    public IterativeLinearSolverEvent(Object source, int iterations) {
        super(source, iterations);
    }

    public abstract RealVector getRightHandSideVector();

    public abstract double getNormOfResidual();

    public RealVector getResidual() {
        throw new MathUnsupportedOperationException();
    }

    public abstract RealVector getSolution();

    public boolean providesResidual() {
        return false;
    }
}

