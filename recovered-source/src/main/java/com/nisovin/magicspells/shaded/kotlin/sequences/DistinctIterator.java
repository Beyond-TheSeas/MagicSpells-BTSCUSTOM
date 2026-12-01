/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.sequences;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.collections.AbstractIterator;
import com.nisovin.magicspells.shaded.kotlin.jvm.functions.Function1;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import java.util.HashSet;
import java.util.Iterator;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000,\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010(\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\b\u0002\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\b\u0012\u0004\u0012\u0002H\u00010\u0003B'\u0012\f\u0010\u0004\u001a\b\u0012\u0004\u0012\u00028\u00000\u0005\u0012\u0012\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0007\u00a2\u0006\u0002\u0010\bJ\b\u0010\f\u001a\u00020\rH\u0014R\u001a\u0010\u0006\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0007X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001e\u0010\t\u001a\u0012\u0012\u0004\u0012\u00028\u00010\nj\b\u0012\u0004\u0012\u00028\u0001`\u000bX\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u0014\u0010\u0004\u001a\b\u0012\u0004\u0012\u00028\u00000\u0005X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u000e"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/sequences/DistinctIterator;", "T", "K", "Lcom/nisovin/magicspells/shaded/kotlin/collections/AbstractIterator;", "source", "", "keySelector", "Lcom/nisovin/magicspells/shaded/kotlin/Function1;", "(Ljava/util/Iterator;Lkotlin/jvm/functions/Function1;)V", "observed", "Ljava/util/HashSet;", "Lcom/nisovin/magicspells/shaded/kotlin/collections/HashSet;", "computeNext", "", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
final class DistinctIterator<T, K>
extends AbstractIterator<T> {
    private final HashSet<K> observed;
    private final Iterator<T> source;
    private final Function1<T, K> keySelector;

    @Override
    protected void computeNext() {
        while (this.source.hasNext()) {
            T next = this.source.next();
            K key = this.keySelector.invoke(next);
            if (!this.observed.add(key)) continue;
            this.setNext(next);
            return;
        }
        this.done();
    }

    public DistinctIterator(@NotNull Iterator<? extends T> source, @NotNull Function1<? super T, ? extends K> keySelector) {
        Intrinsics.checkNotNullParameter(source, "source");
        Intrinsics.checkNotNullParameter(keySelector, "keySelector");
        this.source = source;
        this.keySelector = keySelector;
        this.observed = new HashSet();
    }
}

