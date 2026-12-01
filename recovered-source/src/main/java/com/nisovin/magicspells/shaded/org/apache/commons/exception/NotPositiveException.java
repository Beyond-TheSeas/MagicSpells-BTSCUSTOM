/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooSmallException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;

public class NotPositiveException
extends NumberIsTooSmallException {
    private static final long serialVersionUID = -2250556892093726375L;

    public NotPositiveException(Number value) {
        super(value, (Number)INTEGER_ZERO, true);
    }

    public NotPositiveException(Localizable specific, Number value) {
        super(specific, value, INTEGER_ZERO, true);
    }
}

