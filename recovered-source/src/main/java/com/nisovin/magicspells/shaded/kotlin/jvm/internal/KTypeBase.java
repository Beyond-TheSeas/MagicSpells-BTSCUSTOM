/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.jvm.internal;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.reflect.KType;
import java.lang.reflect.Type;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0012\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\bg\u0018\u00002\u00020\u0001R\u0014\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0004\u0010\u0005\u00a8\u0006\u0006"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/jvm/internal/KTypeBase;", "Lcom/nisovin/magicspells/shaded/kotlin/reflect/KType;", "javaType", "Ljava/lang/reflect/Type;", "getJavaType", "()Ljava/lang/reflect/Type;", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
@SinceKotlin(version="1.4")
public interface KTypeBase
extends KType {
    @Nullable
    public Type getJavaType();
}

