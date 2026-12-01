/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooSmallException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.ExceptionContext;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class NonPositiveDefiniteMatrixException
extends NumberIsTooSmallException {
    private static final long serialVersionUID = 1641613838113738061L;
    private final int index;
    private final double threshold;

    public NonPositiveDefiniteMatrixException(double wrong, int index, double threshold) {
        super(wrong, (Number)threshold, false);
        this.index = index;
        this.threshold = threshold;
        ExceptionContext context = this.getContext();
        context.addMessage(LocalizedFormats.NOT_POSITIVE_DEFINITE_MATRIX, new Object[0]);
        context.addMessage(LocalizedFormats.ARRAY_ELEMENT, wrong, index);
    }

    public int getRow() {
        return this.index;
    }

    public int getColumn() {
        return this.index;
    }

    public double getThreshold() {
        return this.threshold;
    }
}

