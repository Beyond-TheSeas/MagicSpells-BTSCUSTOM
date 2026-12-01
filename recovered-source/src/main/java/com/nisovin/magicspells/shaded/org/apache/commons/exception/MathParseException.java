/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.exception;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalStateException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.ExceptionContextProvider;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class MathParseException
extends MathIllegalStateException
implements ExceptionContextProvider {
    private static final long serialVersionUID = -6024911025449780478L;

    public MathParseException(String wrong, int position, Class<?> type) {
        this.getContext().addMessage(LocalizedFormats.CANNOT_PARSE_AS_TYPE, wrong, position, type.getName());
    }

    public MathParseException(String wrong, int position) {
        this.getContext().addMessage(LocalizedFormats.CANNOT_PARSE, wrong, position);
    }
}

