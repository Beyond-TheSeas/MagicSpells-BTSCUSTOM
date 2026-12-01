/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.properties;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.properties.ReadOnlyProperty;
import com.nisovin.magicspells.shaded.kotlin.reflect.KProperty;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000 \n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\bf\u0018\u0000*\u0006\b\u0000\u0010\u0001 \u0000*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0003J\"\u0010\u0004\u001a\u00028\u00012\u0006\u0010\u0005\u001a\u00028\u00002\n\u0010\u0006\u001a\u0006\u0012\u0002\b\u00030\u0007H\u00a6\u0002\u00a2\u0006\u0002\u0010\bJ*\u0010\t\u001a\u00020\n2\u0006\u0010\u0005\u001a\u00028\u00002\n\u0010\u0006\u001a\u0006\u0012\u0002\b\u00030\u00072\u0006\u0010\u000b\u001a\u00028\u0001H\u00a6\u0002\u00a2\u0006\u0002\u0010\f\u00a8\u0006\r"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/properties/ReadWriteProperty;", "T", "V", "Lcom/nisovin/magicspells/shaded/kotlin/properties/ReadOnlyProperty;", "getValue", "thisRef", "property", "Lcom/nisovin/magicspells/shaded/kotlin/reflect/KProperty;", "(Ljava/lang/Object;Lkotlin/reflect/KProperty;)Ljava/lang/Object;", "setValue", "", "value", "(Ljava/lang/Object;Lkotlin/reflect/KProperty;Ljava/lang/Object;)V", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
public interface ReadWriteProperty<T, V>
extends ReadOnlyProperty<T, V> {
    @Override
    public V getValue(T var1, @NotNull KProperty<?> var2);

    public void setValue(T var1, @NotNull KProperty<?> var2, V var3);
}

