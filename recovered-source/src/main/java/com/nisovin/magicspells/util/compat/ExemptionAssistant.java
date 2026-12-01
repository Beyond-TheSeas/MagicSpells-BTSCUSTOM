/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util.compat;

import java.util.Collection;
import java.util.Collections;
import java.util.function.Supplier;
import org.bukkit.entity.Player;

public interface ExemptionAssistant {
    public <T> T exemptRunnable(Supplier<T> var1, Player var2, Collection<?> var3);

    public Collection<Object> optimizeNodes(Object[] var1);

    default public Collection<?> getPainExemptions() {
        return Collections.emptySet();
    }
}

