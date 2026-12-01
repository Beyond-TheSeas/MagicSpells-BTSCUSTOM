/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.kotlin.collections;

import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.collections.MapWithDefault;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.markers.KMutableMap;
import java.util.Map;
import org.jetbrains.annotations.NotNull;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u0014\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010%\n\u0002\u0018\u0002\n\u0002\b\u0004\bb\u0018\u0000*\u0004\b\u0000\u0010\u0001*\u0004\b\u0001\u0010\u00022\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u00032\u000e\u0012\u0004\u0012\u0002H\u0001\u0012\u0004\u0012\u0002H\u00020\u0004R\u001e\u0010\u0005\u001a\u000e\u0012\u0004\u0012\u00028\u0000\u0012\u0004\u0012\u00028\u00010\u0003X\u00a6\u0004\u00a2\u0006\u0006\u001a\u0004\b\u0006\u0010\u0007\u00a8\u0006\b"}, d2={"Lcom/nisovin/magicspells/shaded/kotlin/collections/MutableMapWithDefault;", "K", "V", "", "Lcom/nisovin/magicspells/shaded/kotlin/collections/MapWithDefault;", "map", "getMap", "()Ljava/util/Map;", "com.nisovin.magicspells.shaded.kotlin-stdlib"})
interface MutableMapWithDefault<K, V>
extends Map<K, V>,
MapWithDefault<K, V>,
KMutableMap {
    @Override
    @NotNull
    public Map<K, V> getMap();
}

