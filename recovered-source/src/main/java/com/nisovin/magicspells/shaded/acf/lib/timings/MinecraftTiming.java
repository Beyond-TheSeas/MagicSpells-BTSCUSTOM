/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  co.aikar.timings.Timing
 *  co.aikar.timings.Timings
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.shaded.acf.lib.timings;

import co.aikar.timings.Timing;
import co.aikar.timings.Timings;
import com.nisovin.magicspells.shaded.acf.lib.timings.MCTiming;
import org.bukkit.plugin.Plugin;

class MinecraftTiming
extends MCTiming {
    private final Timing timing;

    MinecraftTiming(Plugin plugin, String name, MCTiming parent) {
        this.timing = Timings.of((Plugin)plugin, (String)name, parent instanceof MinecraftTiming ? ((MinecraftTiming)parent).timing : null);
    }

    @Override
    public MCTiming startTiming() {
        this.timing.startTimingIfSync();
        return this;
    }

    @Override
    public void stopTiming() {
        this.timing.stopTimingIfSync();
    }
}

