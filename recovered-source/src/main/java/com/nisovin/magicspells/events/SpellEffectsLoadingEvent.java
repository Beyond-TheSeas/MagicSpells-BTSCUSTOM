/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.Event
 *  org.bukkit.event.HandlerList
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.managers.SpellEffectManager;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.jetbrains.annotations.NotNull;

public class SpellEffectsLoadingEvent
extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final MagicSpells plugin;
    private final SpellEffectManager spellEffectManager;

    public SpellEffectsLoadingEvent(MagicSpells plugin, SpellEffectManager spellEffectManager) {
        this.plugin = plugin;
        this.spellEffectManager = spellEffectManager;
    }

    public MagicSpells getPlugin() {
        return this.plugin;
    }

    public SpellEffectManager getSpellEffectManager() {
        return this.spellEffectManager;
    }

    @NotNull
    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}

