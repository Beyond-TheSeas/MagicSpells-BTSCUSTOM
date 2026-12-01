/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealMatrixChangingVisitor;

public class DefaultRealMatrixChangingVisitor
implements RealMatrixChangingVisitor {
    public void start(int rows, int columns, int startRow, int endRow, int startColumn, int endColumn) {
    }

    public double visit(int row, int column, double value) {
        return value;
    }

    public double end() {
        return 0.0;
    }
}

