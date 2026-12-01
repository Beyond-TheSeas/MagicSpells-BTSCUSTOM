/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.ranges;

import com.nisovin.magicspells.shaded.kotlin.ExperimentalUnsignedTypes;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.ULong;
import com.nisovin.magicspells.shaded.kotlin.UnsignedKt;
import com.nisovin.magicspells.shaded.kotlin.collections.ULongIterator;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.DefaultConstructorMarker;
import java.util.NoSuchElementException;

/*
 * Illegal identifiers - consider using --renameillegalidents true
 */
@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0005\b\u0003\u0018\u00002\u00020\u0001B \u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u00f8\u0001\u0000\u00a2\u0006\u0002\u0010\u0007J\t\u0010\n\u001a\u00020\u000bH\u0096\u0002J\u0015\u0010\r\u001a\u00020\u0003H\u0016\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u000e\u0010\u000fR\u0016\u0010\b\u001a\u00020\u0003X\u0082\u0004\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\n\u0002\u0010\tR\u000e\u0010\n\u001a\u00020\u000bX\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0016\u0010\f\u001a\u00020\u0003X\u0082\u000e\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\n\u0002\u0010\tR\u0016\u0010\u0005\u001a\u00020\u0003X\u0082\u0004\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\n\u0002\u0010\t\u0082\u0002\b\n\u0002\b\u0019\n\u0002\b!\u00a8\u0006\u0010"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/ranges/ULongProgressionIterator;", "Lcom/nisovin/magicspells/shaded/kotlin/collections/ULongIterator;", "first", "Lcom/nisovin/magicspells/shaded/kotlin/ULong;", "last", "step", "", "(JJJLkotlin/jvm/internal/DefaultConstructorMarker;)V", "finalElement", "J", "hasNext", "", "next", "nextULong", "nextULong-s-VKNKU", "()J", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
@SinceKotlin(version="1.3")
@ExperimentalUnsignedTypes
final class ULongProgressionIterator
extends ULongIterator {
    private final long finalElement;
    private boolean hasNext;
    private final long step;
    private long next;

    @Override
    public boolean hasNext() {
        return this.hasNext;
    }

    @Override
    public long nextULong-s-VKNKU() {
        long value = this.next;
        if (value == this.finalElement) {
            if (!this.hasNext) {
                throw (Throwable)new NoSuchElementException();
            }
            this.hasNext = false;
        } else {
            long l = this.next;
            long l2 = this.step;
            boolean bl = false;
            this.next = ULong.constructor-impl(l + l2);
        }
        return value;
    }

    private ULongProgressionIterator(long first, long last, long step) {
        boolean bl;
        boolean bl2;
        long l;
        this.finalElement = last;
        if (step > 0L) {
            l = first;
            bl2 = false;
            bl = UnsignedKt.ulongCompare(l, last) <= 0;
        } else {
            l = first;
            bl2 = false;
            bl = UnsignedKt.ulongCompare(l, last) >= 0;
        }
        this.hasNext = bl;
        l = step;
        bl2 = false;
        this.step = ULong.constructor-impl(l);
        this.next = this.hasNext ? first : this.finalElement;
    }

    public /* synthetic */ ULongProgressionIterator(long first, long last, long step, DefaultConstructorMarker $constructor_marker) {
        this(first, last, step);
    }
}

