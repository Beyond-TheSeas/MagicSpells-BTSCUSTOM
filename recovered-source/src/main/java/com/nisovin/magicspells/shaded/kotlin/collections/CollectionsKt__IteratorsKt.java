/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.collections;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.Unit;
import com.nisovin.magicspells.shaded.kotlin.collections.CollectionsKt__IteratorsJVMKt;
import com.nisovin.magicspells.shaded.kotlin.collections.IndexedValue;
import com.nisovin.magicspells.shaded.kotlin.collections.IndexingIterator;
import com.nisovin.magicspells.shaded.kotlin.internal.InlineOnly;
import com.nisovin.magicspells.shaded.kotlin.jvm.functions.Function1;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import java.util.Iterator;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=5, xi=1, d1={"\u0000\u001c\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010(\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\u001a0\u0010\u0000\u001a\u00020\u0001\"\u0004\b\u0000\u0010\u0002*\b\u0012\u0004\u0012\u0002H\u00020\u00032\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u0002H\u0002\u0012\u0004\u0012\u00020\u00010\u0005H\u0086\b\u00f8\u0001\u0000\u001a\u001f\u0010\u0006\u001a\b\u0012\u0004\u0012\u0002H\u00020\u0003\"\u0004\b\u0000\u0010\u0002*\b\u0012\u0004\u0012\u0002H\u00020\u0003H\u0087\n\u001a\"\u0010\u0007\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u0002H\u00020\b0\u0003\"\u0004\b\u0000\u0010\u0002*\b\u0012\u0004\u0012\u0002H\u00020\u0003\u0082\u0002\u0007\n\u0005\b\u009920\u0001\u00a8\u0006\t"}, d2={"forEach", "", "T", "", "operation", "Lcom/nisovin/magicspells/shaded/kotlin/Function1;", "iterator", "withIndex", "Lcom/nisovin/magicspells/shaded/kotlin/collections/IndexedValue;", "com.nisovin.magicspells.shaded.kotlin-stdlib"}, xs="com/nisovin/magicspells/shaded/kotlin/collections/CollectionsKt")
class CollectionsKt__IteratorsKt
extends CollectionsKt__IteratorsJVMKt {
    @InlineOnly
    private static final <T> Iterator<T> iterator(Iterator<? extends T> $this$iterator) {
        int $i$f$iterator = 0;
        Intrinsics.checkNotNullParameter($this$iterator, "$this$iterator");
        return $this$iterator;
    }

    @NotNull
    public static final <T> Iterator<IndexedValue<T>> withIndex(@NotNull Iterator<? extends T> $this$withIndex) {
        Intrinsics.checkNotNullParameter($this$withIndex, "$this$withIndex");
        return new IndexingIterator<T>($this$withIndex);
    }

    public static final <T> void forEach(@NotNull Iterator<? extends T> $this$forEach, @NotNull Function1<? super T, Unit> operation) {
        int $i$f$forEach = 0;
        Intrinsics.checkNotNullParameter($this$forEach, "$this$forEach");
        Intrinsics.checkNotNullParameter(operation, "operation");
        Iterator<T> iterator2 = $this$forEach;
        boolean bl = false;
        Iterator<T> iterator3 = iterator2;
        while (iterator3.hasNext()) {
            T element = iterator3.next();
            operation.invoke(element);
        }
    }
}

