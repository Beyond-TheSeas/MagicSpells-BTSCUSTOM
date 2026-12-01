/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.reflect;

import com.nisovin.magicspells.shaded.kotlin.ExperimentalStdlibApi;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import com.nisovin.magicspells.shaded.kotlin.reflect.TypeImpl;
import com.nisovin.magicspells.shaded.kotlin.reflect.TypesJVMKt;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.Type;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u00002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0000\n\u0002\b\u0002\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\b\u0003\u0018\u00002\u00020\u00012\u00020\u0002B\r\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u00a2\u0006\u0002\u0010\u0005J\u0013\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\tH\u0096\u0002J\b\u0010\n\u001a\u00020\u0004H\u0016J\b\u0010\u000b\u001a\u00020\fH\u0016J\b\u0010\r\u001a\u00020\u000eH\u0016J\b\u0010\u000f\u001a\u00020\fH\u0016R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0010"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/reflect/GenericArrayTypeImpl;", "Ljava/lang/reflect/GenericArrayType;", "Lcom/nisovin/magicspells/shaded/kotlin/reflect/TypeImpl;", "elementType", "Ljava/lang/reflect/Type;", "(Ljava/lang/reflect/Type;)V", "equals", "", "other", "", "getGenericComponentType", "getTypeName", "", "hashCode", "", "toString", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
@ExperimentalStdlibApi
final class GenericArrayTypeImpl
implements GenericArrayType,
TypeImpl {
    private final Type elementType;

    @Override
    @NotNull
    public Type getGenericComponentType() {
        return this.elementType;
    }

    @Override
    @NotNull
    public String getTypeName() {
        return TypesJVMKt.access$typeToString(this.elementType) + "[]";
    }

    public boolean equals(@Nullable Object other) {
        return other instanceof GenericArrayType && Intrinsics.areEqual(this.getGenericComponentType(), ((GenericArrayType)other).getGenericComponentType());
    }

    public int hashCode() {
        return this.getGenericComponentType().hashCode();
    }

    @NotNull
    public String toString() {
        return this.getTypeName();
    }

    public GenericArrayTypeImpl(@NotNull Type elementType) {
        Intrinsics.checkNotNullParameter(elementType, "elementType");
        this.elementType = elementType;
    }
}

