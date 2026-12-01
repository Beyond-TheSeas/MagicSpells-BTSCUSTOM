/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalNumberException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class NotANumberException
extends MathIllegalNumberException {
    private static final long serialVersionUID = 20120906L;

    public NotANumberException() {
        super((Localizable)LocalizedFormats.NAN_NOT_ALLOWED, Double.NaN, new Object[0]);
    }
}

