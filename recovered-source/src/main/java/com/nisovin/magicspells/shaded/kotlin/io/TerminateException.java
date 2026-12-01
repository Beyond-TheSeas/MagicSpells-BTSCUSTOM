/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.io;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.io.FileSystemException;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import java.io.File;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\b\u0002\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004\u00a8\u0006\u0005"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/io/TerminateException;", "Lcom/nisovin/magicspells/shaded/kotlin/io/FileSystemException;", "file", "Ljava/io/File;", "(Ljava/io/File;)V", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
final class TerminateException
extends FileSystemException {
    public TerminateException(@NotNull File file) {
        Intrinsics.checkNotNullParameter(file, "file");
        super(file, null, null, 6, null);
    }
}

