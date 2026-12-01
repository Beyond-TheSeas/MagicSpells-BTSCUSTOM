/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.genetics;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;

public class InvalidRepresentationException
extends MathIllegalArgumentException {
    private static final long serialVersionUID = 1L;

    public InvalidRepresentationException(Localizable pattern, Object ... args2) {
        super(pattern, args2);
    }
}

