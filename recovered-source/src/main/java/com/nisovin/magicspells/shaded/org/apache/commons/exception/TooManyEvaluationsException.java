/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class TooManyEvaluationsException
extends MaxCountExceededException {
    private static final long serialVersionUID = 4330003017885151975L;

    public TooManyEvaluationsException(Number max) {
        super(max);
        this.getContext().addMessage(LocalizedFormats.EVALUATIONS, new Object[0]);
    }
}

