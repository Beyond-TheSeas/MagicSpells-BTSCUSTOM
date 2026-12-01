/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooSmallException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;

public class NotStrictlyPositiveException
extends NumberIsTooSmallException {
    private static final long serialVersionUID = -7824848630829852237L;

    public NotStrictlyPositiveException(Number value) {
        super(value, (Number)INTEGER_ZERO, false);
    }

    public NotStrictlyPositiveException(Localizable specific, Number value) {
        super(specific, value, INTEGER_ZERO, false);
    }
}

