/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.util;

import com.nisovin.magicspells.shaded.org.apache.commons.util.IterationEvent;
import java.util.EventListener;

public interface IterationListener
extends EventListener {
    public void initializationPerformed(IterationEvent var1);

    public void iterationPerformed(IterationEvent var1);

    public void iterationStarted(IterationEvent var1);

    public void terminationPerformed(IterationEvent var1);
}

