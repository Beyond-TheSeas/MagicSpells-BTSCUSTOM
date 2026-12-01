/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.util;

import java.util.EventObject;

public class IterationEvent
extends EventObject {
    private static final long serialVersionUID = 20120128L;
    private final int iterations;

    public IterationEvent(Object source, int iterations) {
        super(source);
        this.iterations = iterations;
    }

    public int getIterations() {
        return this.iterations;
    }
}

