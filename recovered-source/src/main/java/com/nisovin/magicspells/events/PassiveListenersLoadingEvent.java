/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.Event
 *  org.bukkit.event.HandlerList
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.managers.PassiveManager;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class PassiveListenersLoadingEvent
extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final MagicSpells plugin;
    private final PassiveManager passiveManager;

    public PassiveListenersLoadingEvent(MagicSpells plugin, PassiveManager passiveManager) {
        this.plugin = plugin;
        this.passiveManager = passiveManager;
    }

    public MagicSpells getPlugin() {
        return this.plugin;
    }

    public PassiveManager getPassiveManager() {
        return this.passiveManager;
    }

    @NotNull
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}

