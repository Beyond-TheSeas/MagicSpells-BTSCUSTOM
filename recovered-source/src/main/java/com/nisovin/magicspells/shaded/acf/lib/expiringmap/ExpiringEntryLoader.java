/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.acf.lib.expiringmap;

import com.nisovin.magicspells.shaded.acf.lib.expiringmap.ExpiringValue;

public interface ExpiringEntryLoader<K, V> {
    public ExpiringValue<V> load(K var1);
}

