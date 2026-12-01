/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.shaded.acf.lib.timings;

import com.nisovin.magicspells.shaded.acf.lib.timings.EmptyTiming;
import com.nisovin.magicspells.shaded.acf.lib.timings.MCTiming;
import com.nisovin.magicspells.shaded.acf.lib.timings.Minecraft18Timing;
import com.nisovin.magicspells.shaded.acf.lib.timings.MinecraftTiming;
import com.nisovin.magicspells.shaded.acf.lib.timings.SpigotTiming;
import java.lang.reflect.InvocationTargetException;
import org.bukkit.plugin.Plugin;

enum TimingType {
    SPIGOT(true){

        @Override
        MCTiming newTiming(Plugin plugin, String command, MCTiming parent) {
            return new SpigotTiming(command);
        }
    }
    ,
    MINECRAFT{

        @Override
        MCTiming newTiming(Plugin plugin, String command, MCTiming parent) {
            return new MinecraftTiming(plugin, command, parent);
        }
    }
    ,
    MINECRAFT_18{

        @Override
        MCTiming newTiming(Plugin plugin, String command, MCTiming parent) {
            try {
                return new Minecraft18Timing(plugin, command, parent);
            }
            catch (IllegalAccessException | InvocationTargetException e) {
                return new EmptyTiming();
            }
        }
    }
    ,
    EMPTY;

    private final boolean useCache;

    public boolean useCache() {
        return this.useCache;
    }

    private TimingType() {
        this(false);
    }

    private TimingType(boolean useCache) {
        this.useCache = useCache;
    }

    MCTiming newTiming(Plugin plugin, String command, MCTiming parent) {
        return new EmptyTiming();
    }
}

