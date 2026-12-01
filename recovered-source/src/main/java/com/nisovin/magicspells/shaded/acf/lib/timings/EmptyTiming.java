/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.lib.timings;

import com.nisovin.magicspells.shaded.acf.lib.timings.MCTiming;

class EmptyTiming
extends MCTiming {
    EmptyTiming() {
    }

    @Override
    public final MCTiming startTiming() {
        return this;
    }

    @Override
    public final void stopTiming() {
    }
}

