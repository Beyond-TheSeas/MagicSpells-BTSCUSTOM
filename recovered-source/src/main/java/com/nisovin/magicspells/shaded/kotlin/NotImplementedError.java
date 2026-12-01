/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.DefaultConstructorMarker;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0002\u0018\u00002\u00060\u0001j\u0002`\u0002B\u000f\u0012\b\b\u0002\u0010\u0003\u001a\u00020\u0004\u00a2\u0006\u0002\u0010\u0005\u00a8\u0006\u0006"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/NotImplementedError;", "Ljava/lang/Error;", "Lcom/nisovin/magicspells/shaded/kotlin/Error;", "message", "", "(Ljava/lang/String;)V", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
public final class NotImplementedError
extends Error {
    public NotImplementedError(@NotNull String message) {
        Intrinsics.checkNotNullParameter(message, "message");
        super(message);
    }

    public /* synthetic */ NotImplementedError(String string, int n, DefaultConstructorMarker defaultConstructorMarker) {
        if ((n & 1) != 0) {
            string = "An operation is not implemented.";
        }
        this(string);
    }

    public NotImplementedError() {
        this(null, 1, null);
    }
}

