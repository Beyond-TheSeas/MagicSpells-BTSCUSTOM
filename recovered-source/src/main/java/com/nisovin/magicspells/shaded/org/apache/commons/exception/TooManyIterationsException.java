/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class TooManyIterationsException
extends MaxCountExceededException {
    private static final long serialVersionUID = 20121211L;

    public TooManyIterationsException(Number max) {
        super(max);
        this.getContext().addMessage(LocalizedFormats.ITERATIONS, new Object[0]);
    }
}

