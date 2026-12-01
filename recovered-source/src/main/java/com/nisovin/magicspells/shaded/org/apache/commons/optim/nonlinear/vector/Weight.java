/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector;

import com.nisovin.magicspells.shaded.org.apache.commons.linear.DiagonalMatrix;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.NonSquareMatrixException;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealMatrix;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.OptimizationData;

@Deprecated
public class Weight
implements OptimizationData {
    private final RealMatrix weightMatrix;

    public Weight(double[] weight) {
        this.weightMatrix = new DiagonalMatrix(weight);
    }

    public Weight(RealMatrix weight) {
        if (weight.getColumnDimension() != weight.getRowDimension()) {
            throw new NonSquareMatrixException(weight.getColumnDimension(), weight.getRowDimension());
        }
        this.weightMatrix = weight.copy();
    }

    public RealMatrix getWeight() {
        return this.weightMatrix.copy();
    }
}

