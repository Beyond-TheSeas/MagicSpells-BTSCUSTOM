/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MultiDimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class MatrixDimensionMismatchException
extends MultiDimensionMismatchException {
    private static final long serialVersionUID = -8415396756375798143L;

    public MatrixDimensionMismatchException(int wrongRowDim, int wrongColDim, int expectedRowDim, int expectedColDim) {
        super((Localizable)LocalizedFormats.DIMENSIONS_MISMATCH_2x2, new Integer[]{wrongRowDim, wrongColDim}, new Integer[]{expectedRowDim, expectedColDim});
    }

    public int getWrongRowDimension() {
        return this.getWrongDimension(0);
    }

    public int getExpectedRowDimension() {
        return this.getExpectedDimension(0);
    }

    public int getWrongColumnDimension() {
        return this.getWrongDimension(1);
    }

    public int getExpectedColumnDimension() {
        return this.getExpectedDimension(1);
    }
}

