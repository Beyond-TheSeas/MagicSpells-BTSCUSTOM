/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealMatrix;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealVector;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.SingularMatrixException;

public interface DecompositionSolver {
    public RealVector solve(RealVector var1) throws SingularMatrixException;

    public RealMatrix solve(RealMatrix var1) throws SingularMatrixException;

    public boolean isNonSingular();

    public RealMatrix getInverse() throws SingularMatrixException;
}

