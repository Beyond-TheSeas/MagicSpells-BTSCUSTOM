/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.lib.expiringmap.internal;

import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

public class NamedThreadFactory
implements ThreadFactory {
    private final AtomicInteger threadNumber = new AtomicInteger(1);
    private final String nameFormat;

    public NamedThreadFactory(String nameFormat) {
        this.nameFormat = nameFormat;
    }

    @Override
    public Thread newThread(Runnable r) {
        Thread thread2 = new Thread(r, String.format(this.nameFormat, this.threadNumber.getAndIncrement()));
        thread2.setDaemon(true);
        return thread2;
    }
}

