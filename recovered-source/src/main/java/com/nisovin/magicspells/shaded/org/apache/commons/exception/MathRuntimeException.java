/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.ExceptionContext;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.ExceptionContextProvider;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;

public class MathRuntimeException
extends RuntimeException
implements ExceptionContextProvider {
    private static final long serialVersionUID = 20120926L;
    private final ExceptionContext context = new ExceptionContext(this);

    public MathRuntimeException(Localizable pattern, Object ... args2) {
        this.context.addMessage(pattern, args2);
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

