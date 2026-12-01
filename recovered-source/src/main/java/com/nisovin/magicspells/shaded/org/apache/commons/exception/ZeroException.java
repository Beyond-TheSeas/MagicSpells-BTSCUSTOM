/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalNumberException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class ZeroException
extends MathIllegalNumberException {
    private static final long serialVersionUID = -1960874856936000015L;

    public ZeroException() {
        this((Localizable)LocalizedFormats.ZERO_NOT_ALLOWED, new Object[0]);
    }

    public ZeroException(Localizable specific, Object ... arguments) {
        super(specific, INTEGER_ZERO, arguments);
    }
}

