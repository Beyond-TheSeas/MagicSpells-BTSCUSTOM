/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.lib.timings;

public abstract class MCTiming
implements AutoCloseable {
    public abstract MCTiming startTiming();

    public abstract void stopTiming();

    @Override
    public void close() {
        this.stopTiming();
    }
}

