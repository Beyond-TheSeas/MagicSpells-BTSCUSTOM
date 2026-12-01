/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.BaseSecantSolver;

public class IllinoisSolver
extends BaseSecantSolver {
    public IllinoisSolver() {
        super(1.0E-6, BaseSecantSolver.Method.ILLINOIS);
    }

    public IllinoisSolver(double absoluteAccuracy) {
        super(absoluteAccuracy, BaseSecantSolver.Method.ILLINOIS);
    }

    public IllinoisSolver(double relativeAccuracy, double absoluteAccuracy) {
        super(relativeAccuracy, absoluteAccuracy, BaseSecantSolver.Method.ILLINOIS);
    }

    public IllinoisSolver(double relativeAccuracy, double absoluteAccuracy, double functionValueAccuracy) {
        super(relativeAccuracy, absoluteAccuracy, functionValueAccuracy, BaseSecantSolver.Method.PEGASUS);
    }
}

