/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Cancellable
 *  org.bukkit.event.Event
 *  org.bukkit.event.HandlerList
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.Spell;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class SpellForgetEvent
extends Event
implements Cancellable {
    private static final HandlerList handlers = new HandlerList();
    private final Spell spell;
    private final Player forgetter;
    private boolean cancelled;

    public SpellForgetEvent(Spell spell, Player forgetter) {
        this.spell = spell;
        this.forgetter = forgetter;
    }

    public Player getForgetter() {
        return this.forgetter;
    }

    public Spell getSpell() {
        return this.spell;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}

