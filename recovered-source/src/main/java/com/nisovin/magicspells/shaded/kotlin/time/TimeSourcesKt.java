/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.time;

import com.nisovin.magicspells.shaded.kotlin.Deprecated;
import com.nisovin.magicspells.shaded.kotlin.DeprecationLevel;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.ReplaceWith;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.time.ExperimentalTime;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=2, d1={"\u0000B\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004*\\\b\u0007\u0010\u0000\"\u00020\u00012\u00020\u0001B\f\b\u0002\u0012\b\b\u0003\u0012\u0004\b\b(\u0004B\u0002\b\u0005B<\b\u0006\u0012\b\b\u0007\u0012\u0004\b\b(\b\u0012\"\b\t\u0012\u001e\b\u000bB\u001a\b\n\u0012\f\b\u000b\u0012\b\b\fJ\u0004\b\b(\f\u0012\b\b\r\u0012\u0004\b\b(\u000e\u0012\n\b\u000f\u0012\u0006\b\n0\u00108\u0011*\\\b\u0007\u0010\u0012\"\u00020\u00132\u00020\u0013B\f\b\u0002\u0012\b\b\u0003\u0012\u0004\b\b(\u0004B\u0002\b\u0005B<\b\u0006\u0012\b\b\u0007\u0012\u0004\b\b(\u0014\u0012\"\b\t\u0012\u001e\b\u000bB\u001a\b\n\u0012\f\b\u000b\u0012\b\b\fJ\u0004\b\b(\u0015\u0012\b\b\r\u0012\u0004\b\b(\u0016\u0012\n\b\u000f\u0012\u0006\b\n0\u00108\u0011*\\\b\u0007\u0010\u0017\"\u00020\u00182\u00020\u0018B\f\b\u0002\u0012\b\b\u0003\u0012\u0004\b\b(\u0004B\u0002\b\u0005B<\b\u0006\u0012\b\b\u0007\u0012\u0004\b\b(\u0019\u0012\"\b\t\u0012\u001e\b\u000bB\u001a\b\n\u0012\f\b\u000b\u0012\b\b\fJ\u0004\b\b(\u001a\u0012\b\b\r\u0012\u0004\b\b(\u001b\u0012\n\b\u000f\u0012\u0006\b\n0\u00108\u0011*\\\b\u0007\u0010\u001c\"\u00020\u001d2\u00020\u001dB\f\b\u0002\u0012\b\b\u0003\u0012\u0004\b\b(\u0004B\u0002\b\u0005B<\b\u0006\u0012\b\b\u0007\u0012\u0004\b\b(\u001e\u0012\"\b\t\u0012\u001e\b\u000bB\u001a\b\n\u0012\f\b\u000b\u0012\b\b\fJ\u0004\b\b(\u001f\u0012\b\b\r\u0012\u0004\b\b( \u0012\n\b\u000f\u0012\u0006\b\n0\u00108\u0011\u00a8\u0006!"}, d2={"AbstractDoubleClock", "Lcom/nisovin/magicspells/shaded/kotlin/time/AbstractDoubleTimeSource;", "Lcom/nisovin/magicspells/shaded/kotlin/SinceKotlin;", "version", "1.3", "Lcom/nisovin/magicspells/shaded/kotlin/time/ExperimentalTime;", "Lcom/nisovin/magicspells/shaded/kotlin/Deprecated;", "message", "Use AbstractDoubleTimeSource instead.", "replaceWith", "Lcom/nisovin/magicspells/shaded/kotlin/ReplaceWith;", "imports", "com.nisovin.magicspells.shaded.kotlin.time.AbstractDoubleTimeSource", "expression", "AbstractDoubleTimeSource", "level", "Lcom/nisovin/magicspells/shaded/kotlin/DeprecationLevel;", "ERROR", "AbstractLongClock", "Lcom/nisovin/magicspells/shaded/kotlin/time/AbstractLongTimeSource;", "Use AbstractLongTimeSource instead.", "com.nisovin.magicspells.shaded.kotlin.time.AbstractLongTimeSource", "AbstractLongTimeSource", "MonoClock", "Lcom/nisovin/magicspells/shaded/kotlin/time/TimeSource$Monotonic;", "Use TimeSource.Monotonic instead.", "com.nisovin.magicspells.shaded.kotlin.time.TimeSource", "TimeSource.Monotonic", "TestClock", "Lcom/nisovin/magicspells/shaded/kotlin/time/TestTimeSource;", "Use TestTimeSource instead.", "com.nisovin.magicspells.shaded.kotlin.time.TestTimeSource", "TestTimeSource", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
public final class TimeSourcesKt {
    @Deprecated(message="Use TimeSource.Monotonic instead.", replaceWith=@ReplaceWith(imports={"com.nisovin.magicspells.shaded.kotlin.time.TimeSource"}, expression="TimeSource.Monotonic"), level=DeprecationLevel.ERROR)
    @SinceKotlin(version="1.3")
    @ExperimentalTime
    public static /* synthetic */ void MonoClock$annotations() {
    }

    @Deprecated(message="Use AbstractLongTimeSource instead.", replaceWith=@ReplaceWith(imports={"com.nisovin.magicspells.shaded.kotlin.time.AbstractLongTimeSource"}, expression="AbstractLongTimeSource"), level=DeprecationLevel.ERROR)
    @SinceKotlin(version="1.3")
    @ExperimentalTime
    public static /* synthetic */ void AbstractLongClock$annotations() {
    }

    @Deprecated(message="Use AbstractDoubleTimeSource instead.", replaceWith=@ReplaceWith(imports={"com.nisovin.magicspells.shaded.kotlin.time.AbstractDoubleTimeSource"}, expression="AbstractDoubleTimeSource"), level=DeprecationLevel.ERROR)
    @SinceKotlin(version="1.3")
    @ExperimentalTime
    public static /* synthetic */ void AbstractDoubleClock$annotations() {
    }

    @Deprecated(message="Use TestTimeSource instead.", replaceWith=@ReplaceWith(imports={"com.nisovin.magicspells.shaded.kotlin.time.TestTimeSource"}, expression="TestTimeSource"), level=DeprecationLevel.ERROR)
    @SinceKotlin(version="1.3")
    @ExperimentalTime
    public static /* synthetic */ void TestClock$annotations() {
    }
}

