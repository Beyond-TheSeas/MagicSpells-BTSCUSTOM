/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.Event
 *  org.bukkit.event.HandlerList
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.managers.ConditionManager;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class ConditionsLoadingEvent
extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final MagicSpells plugin;
    private final ConditionManager conditionManager;

    public ConditionsLoadingEvent(MagicSpells plugin, ConditionManager conditionManager) {
        this.plugin = plugin;
        this.conditionManager = conditionManager;
    }

    public MagicSpells getPlugin() {
        return this.plugin;
    }

    public ConditionManager getConditionManager() {
        return this.conditionManager;
    }

    @NotNull
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}

