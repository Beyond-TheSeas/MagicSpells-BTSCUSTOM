/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.ExceptionContext;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.ExceptionContextProvider;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

public class MathIllegalStateException
extends IllegalStateException
implements ExceptionContextProvider {
    private static final long serialVersionUID = -6024911025449780478L;
    private final ExceptionContext context = new ExceptionContext(this);

    public MathIllegalStateException(Localizable pattern, Object ... args2) {
        this.context.addMessage(pattern, args2);
    }

    public MathIllegalStateException(Throwable cause, Localizable pattern, Object ... args2) {
        super(cause);
        this.context.addMessage(pattern, args2);
    }

    public MathIllegalStateException() {
        this(LocalizedFormats.ILLEGAL_STATE, new Object[0]);
    }

    public ExceptionContext getContext() {
        return this.context;
    }

    public String getMessage() {
        return this.context.getMessage();
    }

    public String getLocalizedMessage() {
        return this.context.getLocalizedMessage();
    }
}

