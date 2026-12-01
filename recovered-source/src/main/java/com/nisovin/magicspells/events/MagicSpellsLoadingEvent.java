/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.Event
 *  org.bukkit.event.HandlerList
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.MagicSpells;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class MagicSpellsLoadingEvent
extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final MagicSpells plugin;

    public MagicSpellsLoadingEvent(MagicSpells plugin) {
        this.plugin = plugin;
    }

    public MagicSpells getPlugin() {
        return this.plugin;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}

