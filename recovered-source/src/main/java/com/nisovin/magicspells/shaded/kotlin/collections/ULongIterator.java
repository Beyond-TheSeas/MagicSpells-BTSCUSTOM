/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.collections;

import com.nisovin.magicspells.shaded.kotlin.ExperimentalUnsignedTypes;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.ULong;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.markers.KMappedMarker;
import java.util.Iterator;

/*
 * Illegal identifiers - consider using --renameillegalidents true
 */
@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0010\n\u0002\u0018\u0002\n\u0002\u0010(\n\u0002\u0018\u0002\n\u0002\b\u0007\b'\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0003J\u0016\u0010\u0004\u001a\u00020\u0002H\u0086\u0002\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\u0005\u0010\u0006J\u0015\u0010\u0007\u001a\u00020\u0002H&\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0004\b\b\u0010\u0006\u00f8\u0001\u0000\u0082\u0002\b\n\u0002\b\u0019\n\u0002\b!\u00a8\u0006\t"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/collections/ULongIterator;", "", "Lcom/nisovin/magicspells/shaded/kotlin/ULong;", "()V", "next", "next-s-VKNKU", "()J", "nextULong", "nextULong-s-VKNKU", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
@SinceKotlin(version="1.3")
@ExperimentalUnsignedTypes
public abstract class ULongIterator
implements Iterator<ULong>,
KMappedMarker {
    public final long next-s-VKNKU() {
        return this.nextULong-s-VKNKU();
    }

    public abstract long nextULong-s-VKNKU();

    @Override
    public void remove() {
        throw new UnsupportedOperationException("Operation is not supported for read-only collection");
    }
}

