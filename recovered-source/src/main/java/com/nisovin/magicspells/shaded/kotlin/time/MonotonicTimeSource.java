/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.time;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.time.AbstractLongTimeSource;
import com.nisovin.magicspells.shaded.kotlin.time.ExperimentalTime;
import com.nisovin.magicspells.shaded.kotlin.time.TimeSource;
import java.util.concurrent.TimeUnit;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u001c\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u000e\n\u0000\b\u00c1\u0002\u0018\u00002\u00020\u00012\u00020\u0002B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0003J\b\u0010\u0004\u001a\u00020\u0005H\u0014J\b\u0010\u0006\u001a\u00020\u0007H\u0016\u00a8\u0006\b"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/time/MonotonicTimeSource;", "Lcom/nisovin/magicspells/shaded/kotlin/time/AbstractLongTimeSource;", "Lcom/nisovin/magicspells/shaded/kotlin/time/TimeSource;", "()V", "read", "", "toString", "", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
@SinceKotlin(version="1.3")
@ExperimentalTime
public final class MonotonicTimeSource
extends AbstractLongTimeSource
implements TimeSource {
    public static final MonotonicTimeSource INSTANCE;

    @Override
    protected long read() {
        return System.nanoTime();
    }

    @NotNull
    public String toString() {
        return "TimeSource(System.nanoTime())";
    }

    private MonotonicTimeSource() {
        super(TimeUnit.NANOSECONDS);
    }

    static {
        MonotonicTimeSource monotonicTimeSource;
        INSTANCE = monotonicTimeSource = new MonotonicTimeSource();
    }
}

