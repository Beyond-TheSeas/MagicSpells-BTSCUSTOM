/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.sequences;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.collections.EmptyIterator;
import com.nisovin.magicspells.shaded.kotlin.sequences.DropTakeSequence;
import com.nisovin.magicspells.shaded.kotlin.sequences.Sequence;
import java.util.Iterator;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0001\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010(\n\u0002\b\u0002\b\u00c2\u0002\u0018\u00002\b\u0012\u0004\u0012\u00020\u00020\u00012\b\u0012\u0004\u0012\u00020\u00020\u0003B\u0007\b\u0002\u00a2\u0006\u0002\u0010\u0004J\u0010\u0010\u0005\u001a\u00020\u00002\u0006\u0010\u0006\u001a\u00020\u0007H\u0016J\u000f\u0010\b\u001a\b\u0012\u0004\u0012\u00020\u00020\tH\u0096\u0002J\u0010\u0010\n\u001a\u00020\u00002\u0006\u0010\u0006\u001a\u00020\u0007H\u0016\u00a8\u0006\u000b"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/sequences/EmptySequence;", "Lcom/nisovin/magicspells/shaded/kotlin/sequences/Sequence;", "", "Lcom/nisovin/magicspells/shaded/kotlin/sequences/DropTakeSequence;", "()V", "drop", "n", "", "iterator", "", "take", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
final class EmptySequence
implements Sequence,
DropTakeSequence {
    public static final EmptySequence INSTANCE;

    @Override
    @NotNull
    public Iterator iterator() {
        return EmptyIterator.INSTANCE;
    }

    @NotNull
    public EmptySequence drop(int n) {
        return INSTANCE;
    }

    @NotNull
    public EmptySequence take(int n) {
        return INSTANCE;
    }

    private EmptySequence() {
    }

    static {
        EmptySequence emptySequence;
        INSTANCE = emptySequence = new EmptySequence();
    }
}

