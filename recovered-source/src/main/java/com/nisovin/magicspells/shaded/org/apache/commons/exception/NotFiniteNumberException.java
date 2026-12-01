/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalNumberException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class NotFiniteNumberException
extends MathIllegalNumberException {
    private static final long serialVersionUID = -6100997100383932834L;

    public NotFiniteNumberException(Number wrong, Object ... args2) {
        this((Localizable)LocalizedFormats.NOT_FINITE_NUMBER, wrong, args2);
    }

    public NotFiniteNumberException(Localizable specific, Number wrong, Object ... args2) {
        super(specific, wrong, args2);
    }
}

