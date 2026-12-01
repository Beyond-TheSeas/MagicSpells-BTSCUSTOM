/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.time;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import com.nisovin.magicspells.shaded.kotlin.time.ExperimentalTime;
import java.util.concurrent.TimeUnit;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=5, xi=1, d1={"\u0000$\n\u0000\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u001a(\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00012\n\u0010\u0003\u001a\u00060\u0004j\u0002`\u00052\n\u0010\u0006\u001a\u00060\u0004j\u0002`\u0005H\u0001*\u001e\b\u0007\u0010\u0007\"\u00020\u00042\u00020\u0004B\f\b\b\u0012\b\b\t\u0012\u0004\b\b(\nB\u0002\b\u000b\u00a8\u0006\f"}, d2={"convertDurationUnit", "", "value", "sourceUnit", "Ljava/util/concurrent/TimeUnit;", "Lcom/nisovin/magicspells/shaded/kotlin/time/DurationUnit;", "targetUnit", "DurationUnit", "Lcom/nisovin/magicspells/shaded/kotlin/SinceKotlin;", "version", "1.3", "Lcom/nisovin/magicspells/shaded/kotlin/time/ExperimentalTime;", "com.nisovin.magicspells.shaded.kotlin-stdlib"}, xs="com/nisovin/magicspells/shaded/kotlin/time/DurationUnitKt")
class DurationUnitKt__DurationUnitJvmKt {
    @SinceKotlin(version="1.3")
    @ExperimentalTime
    public static /* synthetic */ void DurationUnit$annotations() {
    }

    @SinceKotlin(version="1.3")
    @ExperimentalTime
    public static final double convertDurationUnit(double value, @NotNull TimeUnit sourceUnit, @NotNull TimeUnit targetUnit) {
        Intrinsics.checkNotNullParameter((Object)sourceUnit, "sourceUnit");
        Intrinsics.checkNotNullParameter((Object)targetUnit, "targetUnit");
        long sourceInTargets = targetUnit.convert(1L, sourceUnit);
        if (sourceInTargets > 0L) {
            return value * (double)sourceInTargets;
        }
        long otherInThis = sourceUnit.convert(1L, targetUnit);
        return value / (double)otherInThis;
    }
}

