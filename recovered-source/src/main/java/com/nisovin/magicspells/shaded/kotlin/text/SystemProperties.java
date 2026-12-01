/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.text;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.jvm.JvmField;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\b\u00c2\u0002\u0018\u00002\u00020\u0001B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0002R\u0010\u0010\u0003\u001a\u00020\u00048\u0006X\u0087\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0005"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/text/SystemProperties;", "", "()V", "LINE_SEPARATOR", "", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
final class SystemProperties {
    @JvmField
    @NotNull
    public static final String LINE_SEPARATOR;
    public static final SystemProperties INSTANCE;

    private SystemProperties() {
    }

    static {
        SystemProperties systemProperties;
        INSTANCE = systemProperties = new SystemProperties();
        String string = System.getProperty("line.separator");
        Intrinsics.checkNotNull(string);
        LINE_SEPARATOR = string;
    }
}

