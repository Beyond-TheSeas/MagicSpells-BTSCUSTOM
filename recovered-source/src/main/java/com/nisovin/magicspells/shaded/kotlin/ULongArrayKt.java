/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin;

import com.nisovin.magicspells.shaded.kotlin.ExperimentalUnsignedTypes;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.SinceKotlin;
import com.nisovin.magicspells.shaded.kotlin.ULong;
import com.nisovin.magicspells.shaded.kotlin.ULongArray;
import com.nisovin.magicspells.shaded.kotlin.internal.InlineOnly;
import com.nisovin.magicspells.shaded.kotlin.jvm.functions.Function1;

/*
 * Illegal identifiers - consider using --renameillegalidents true
 */
@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=2, d1={"\u0000\u001a\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\u001a0\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\u0012\u0010\u0004\u001a\u000e\u0012\u0004\u0012\u00020\u0003\u0012\u0004\u0012\u00020\u00060\u0005H\u0087\b\u00f8\u0001\u0000\u00f8\u0001\u0001\u00a2\u0006\u0002\u0010\u0007\u001a\u001f\u0010\b\u001a\u00020\u00012\n\u0010\t\u001a\u00020\u0001\"\u00020\u0006H\u0087\b\u00f8\u0001\u0000\u00a2\u0006\u0004\b\n\u0010\u000b\u0082\u0002\u000b\n\u0002\b\u0019\n\u0005\b\u009920\u0001\u00a8\u0006\f"}, d2={"ULongArray", "Lcom/nisovin/magicspells/shaded/kotlin/ULongArray;", "size", "", "init", "Lcom/nisovin/magicspells/shaded/kotlin/Function1;", "Lcom/nisovin/magicspells/shaded/kotlin/ULong;", "(ILkotlin/jvm/functions/Function1;)[J", "ulongArrayOf", "elements", "ulongArrayOf-QwZRm1k", "([J)[J", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
public final class ULongArrayKt {
    /*
     * WARNING - void declaration
     */
    @SinceKotlin(version="1.3")
    @ExperimentalUnsignedTypes
    @InlineOnly
    private static final long[] ULongArray(int size, Function1<? super Integer, ULong> init) {
        int $i$f$ULongArray = 0;
        long[] lArray = new long[size];
        int n = 0;
        while (n < size) {
            long l;
            void index;
            int n2 = n;
            int n3 = n++;
            long[] lArray2 = lArray;
            boolean bl = false;
            long l2 = init.invoke((Integer)((int)index)).unbox-impl();
            boolean bl2 = false;
            lArray2[n3] = l = l2;
        }
        return ULongArray.constructor-impl(lArray);
    }

    @SinceKotlin(version="1.3")
    @ExperimentalUnsignedTypes
    @InlineOnly
    private static final long[] ulongArrayOf-QwZRm1k(long ... elements) {
        int n = 0;
        return elements;
    }
}

