/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.text;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.markers.KMappedMarker;
import com.nisovin.magicspells.shaded.kotlin.text.MatchGroup;
import java.util.Collection;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0016\n\u0002\u0018\u0002\n\u0002\u0010\u001e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\bf\u0018\u00002\n\u0012\u0006\u0012\u0004\u0018\u00010\u00020\u0001J\u0013\u0010\u0003\u001a\u0004\u0018\u00010\u00022\u0006\u0010\u0004\u001a\u00020\u0005H\u00a6\u0002\u00a8\u0006\u0006"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/text/MatchGroupCollection;", "", "Lcom/nisovin/magicspells/shaded/kotlin/text/MatchGroup;", "get", "index", "", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
public interface MatchGroupCollection
extends Collection<MatchGroup>,
KMappedMarker {
    @Nullable
    public MatchGroup get(int var1);
}

