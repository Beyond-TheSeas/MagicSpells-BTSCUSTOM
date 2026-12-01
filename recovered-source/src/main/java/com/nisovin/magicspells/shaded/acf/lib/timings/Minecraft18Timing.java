/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.shaded.acf.lib.timings;

import com.nisovin.magicspells.shaded.acf.lib.timings.MCTiming;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import org.bukkit.Bukkit;
import org.bukkit.plugin.Plugin;

class Minecraft18Timing
extends MCTiming {
    private final Object timing;
    private static Method startTiming;
    private static Method stopTiming;
    private static Method of;

    Minecraft18Timing(Plugin plugin, String name, MCTiming parent) throws InvocationTargetException, IllegalAccessException {
        this.timing = of.invoke(null, plugin, name, parent instanceof Minecraft18Timing ? ((Minecraft18Timing)parent).timing : null);
    }

    @Override
    public MCTiming startTiming() {
        try {
            if (startTiming != null) {
                startTiming.invoke(this.timing, new Object[0]);
            }
        }
        catch (IllegalAccessException | InvocationTargetException reflectiveOperationException) {
            // empty catch block
        }
        return this;
    }

    @Override
    public void stopTiming() {
        try {
            if (stopTiming != null) {
                stopTiming.invoke(this.timing, new Object[0]);
            }
        }
        catch (IllegalAccessException | InvocationTargetException reflectiveOperationException) {
            // empty catch block
        }
    }

    static {
        try {
            Class<?> timing = Class.forName("co.aikar.timings.Timing");
            Class<?> timings = Class.forName("co.aikar.timings.Timings");
            startTiming = timing.getDeclaredMethod("startTimingIfSync", new Class[0]);
            stopTiming = timing.getDeclaredMethod("stopTimingIfSync", new Class[0]);
            of = timings.getDeclaredMethod("of", Plugin.class, String.class, timing);
        }
        catch (ClassNotFoundException | NoSuchMethodException e) {
            e.printStackTrace();
            Bukkit.getLogger().severe("Timings18 failed to initialize correctly. Stuff's going to be broken.");
        }
    }
}

