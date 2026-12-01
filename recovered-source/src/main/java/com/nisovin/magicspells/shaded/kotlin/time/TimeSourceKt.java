/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.time;

import com.nisovin.magicspells.shaded.kotlin.Deprecated;
import com.nisovin.magicspells.shaded.kotlin.DeprecationLevel;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.ReplaceWith;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.internal.InlineOnly;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import com.nisovin.magicspells.shaded.kotlin.time.ExperimentalTime;
import com.nisovin.magicspells.shaded.kotlin.time.TimeMark;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=2, d1={"\u0000>\n\u0000\n\u0002\u0010\b\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0006\u001a\u0015\u0010\u0000\u001a\u00020\u0001*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u0002H\u0087\n\u001a\u001d\u0010\u0004\u001a\u00020\u0005*\u00020\u00022\u0006\u0010\u0003\u001a\u00020\u0002H\u0087\n\u00f8\u0001\u0000\u00a2\u0006\u0002\u0010\u0006*\\\b\u0007\u0010\u0007\"\u00020\b2\u00020\bB\f\b\t\u0012\b\b\n\u0012\u0004\b\b(\u000bB\u0002\b\fB<\b\r\u0012\b\b\u000e\u0012\u0004\b\b(\u000f\u0012\"\b\u0010\u0012\u001e\b\u000bB\u001a\b\u0011\u0012\f\b\u0012\u0012\b\b\fJ\u0004\b\b(\u0013\u0012\b\b\u0014\u0012\u0004\b\b(\u0015\u0012\n\b\u0016\u0012\u0006\b\n0\u00178\u0018*\\\b\u0007\u0010\u0019\"\u00020\u00022\u00020\u0002B\f\b\t\u0012\b\b\n\u0012\u0004\b\b(\u000bB\u0002\b\fB<\b\r\u0012\b\b\u000e\u0012\u0004\b\b(\u001a\u0012\"\b\u0010\u0012\u001e\b\u000bB\u001a\b\u0011\u0012\f\b\u0012\u0012\b\b\fJ\u0004\b\b(\u001b\u0012\b\b\u0014\u0012\u0004\b\b(\u001c\u0012\n\b\u0016\u0012\u0006\b\n0\u00178\u0018\u0082\u0002\u0004\n\u0002\b\u0019\u00a8\u0006\u001d"}, d2={"compareTo", "", "Lcom/nisovin/magicspells/shaded/kotlin/time/TimeMark;", "other", "minus", "Lcom/nisovin/magicspells/shaded/kotlin/time/Duration;", "(Lkotlin/time/TimeMark;Lkotlin/time/TimeMark;)D", "Clock", "Lcom/nisovin/magicspells/shaded/kotlin/time/TimeSource;", "Lcom/nisovin/magicspells/shaded/kotlin/SinceKotlin;", "version", "1.3", "Lcom/nisovin/magicspells/shaded/kotlin/time/ExperimentalTime;", "Lcom/nisovin/magicspells/shaded/kotlin/Deprecated;", "message", "Use TimeSource interface instead.", "replaceWith", "Lcom/nisovin/magicspells/shaded/kotlin/ReplaceWith;", "imports", "com.nisovin.magicspells.shaded.kotlin.time.TimeSource", "expression", "TimeSource", "level", "Lcom/nisovin/magicspells/shaded/kotlin/DeprecationLevel;", "ERROR", "ClockMark", "Use TimeMark class instead.", "com.nisovin.magicspells.shaded.kotlin.time.TimeMark", "TimeMark", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
public final class TimeSourceKt {
    @Deprecated(message="Subtracting one TimeMark from another is not a well defined operation because these time marks could have been obtained from the different time sources.", level=DeprecationLevel.ERROR)
    @ExperimentalTime
    @SinceKotlin(version="1.3")
    @InlineOnly
    private static final double minus(TimeMark $this$minus, TimeMark other) {
        int $i$f$minus = 0;
        Intrinsics.checkNotNullParameter($this$minus, "$this$minus");
        throw (Throwable)new Error("Operation is disallowed.");
    }

    @Deprecated(message="Comparing one TimeMark to another is not a well defined operation because these time marks could have been obtained from the different time sources.", level=DeprecationLevel.ERROR)
    @ExperimentalTime
    @SinceKotlin(version="1.3")
    @InlineOnly
    private static final int compareTo(TimeMark $this$compareTo, TimeMark other) {
        int $i$f$compareTo = 0;
        Intrinsics.checkNotNullParameter($this$compareTo, "$this$compareTo");
        throw (Throwable)new Error("Operation is disallowed.");
    }

    @Deprecated(message="Use TimeSource interface instead.", replaceWith=@ReplaceWith(imports={"com.nisovin.magicspells.shaded.kotlin.time.TimeSource"}, expression="TimeSource"), level=DeprecationLevel.ERROR)
    @SinceKotlin(version="1.3")
    @ExperimentalTime
    public static /* synthetic */ void Clock$annotations() {
    }

    @Deprecated(message="Use TimeMark class instead.", replaceWith=@ReplaceWith(imports={"com.nisovin.magicspells.shaded.kotlin.time.TimeMark"}, expression="TimeMark"), level=DeprecationLevel.ERROR)
    @SinceKotlin(version="1.3")
    @ExperimentalTime
    public static /* synthetic */ void ClockMark$annotations() {
    }
}

