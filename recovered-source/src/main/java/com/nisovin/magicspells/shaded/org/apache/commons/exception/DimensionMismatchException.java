/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalNumberException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class DimensionMismatchException
extends MathIllegalNumberException {
    private static final long serialVersionUID = -8415396756375798143L;
    private final int dimension;

    public DimensionMismatchException(Localizable specific, int wrong, int expected) {
        super(specific, wrong, expected);
        this.dimension = expected;
    }

    public DimensionMismatchException(int wrong, int expected) {
        this((Localizable)LocalizedFormats.DIMENSIONS_MISMATCH_SIMPLE, wrong, expected);
    }

    public int getDimension() {
        return this.dimension;
    }
}

