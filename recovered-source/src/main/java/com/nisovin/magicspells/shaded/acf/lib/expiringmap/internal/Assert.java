/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.lib.expiringmap.internal;

import java.util.NoSuchElementException;

public final class Assert {
    private Assert() {
    }

    public static <T> T notNull(T reference, String parameterName) {
        if (reference == null) {
            throw new NullPointerException(parameterName + " cannot be null");
        }
        return reference;
    }

    public static void operation(boolean condition, String message) {
        if (!condition) {
            throw new UnsupportedOperationException(message);
        }
    }

    public static void state(boolean expression, String errorMessageFormat, Object ... args2) {
        if (!expression) {
            throw new IllegalStateException(String.format(errorMessageFormat, args2));
        }
    }

    public static void element(Object element, Object key) {
        if (element == null) {
            throw new NoSuchElementException(key.toString());
        }
    }
}

