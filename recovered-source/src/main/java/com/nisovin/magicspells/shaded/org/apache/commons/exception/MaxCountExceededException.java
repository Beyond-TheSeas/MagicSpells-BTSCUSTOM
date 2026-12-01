/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalStateException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class MaxCountExceededException
extends MathIllegalStateException {
    private static final long serialVersionUID = 4330003017885151975L;
    private final Number max;

    public MaxCountExceededException(Number max) {
        this((Localizable)LocalizedFormats.MAX_COUNT_EXCEEDED, max, new Object[0]);
    }

    public MaxCountExceededException(Localizable specific, Number max, Object ... args2) {
        this.getContext().addMessage(specific, max, args2);
        this.max = max;
    }

    public Number getMax() {
        return this.max;
    }
}

