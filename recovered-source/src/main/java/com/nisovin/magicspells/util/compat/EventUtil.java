/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.event.Event
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.util.compat;

import com.nisovin.magicspells.MagicSpells;
import org.bukkit.Bukkit;
import org.bukkit.event.Event;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

public class EventUtil {
    public static void call(Event event) {
        Bukkit.getPluginManager().callEvent(event);
    }

    public static void register(Listener listener, Plugin plugin) {
        Bukkit.getPluginManager().registerEvents(listener, plugin);
    }

    public static void register(Listener listener) {
        EventUtil.register(listener, (Plugin)MagicSpells.plugin);
    }
}

