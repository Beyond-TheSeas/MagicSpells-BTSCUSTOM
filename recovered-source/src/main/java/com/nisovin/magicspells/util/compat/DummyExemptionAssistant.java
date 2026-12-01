/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util.compat;

import com.nisovin.magicspells.util.compat.ExemptionAssistant;
import java.util.Collection;
import java.util.function.Supplier;
import org.bukkit.entity.Player;

public class DummyExemptionAssistant
implements ExemptionAssistant {
    @Override
    public <T> T exemptRunnable(Supplier<T> runnable, Player player, Collection<?> nodes) {
        return runnable.get();
    }

    @Override
    public Collection<Object> optimizeNodes(Object[] nodes) {
        return null;
    }
}

