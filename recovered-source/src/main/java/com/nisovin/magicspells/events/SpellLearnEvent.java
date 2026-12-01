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

public class SpellLearnEvent
extends Event
implements Cancellable {
    private static final HandlerList handlers = new HandlerList();
    private final Spell spell;
    private final Player learner;
    private final LearnSource source;
    private final Object teacher;
    private boolean cancelled;

    public SpellLearnEvent(Spell spell, Player learner, LearnSource source, Object teacher) {
        this.spell = spell;
        this.learner = learner;
        this.source = source;
        this.teacher = teacher;
        this.cancelled = false;
    }

    public Spell getSpell() {
        return this.spell;
    }

    public Player getLearner() {
        return this.learner;
    }

    public LearnSource getSource() {
        return this.source;
    }

    public Object getTeacher() {
        return this.teacher;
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

    public static enum LearnSource {
        TEACH,
        SPELLBOOK,
        TOME,
        MAGIC_XP,
        OTHER;

    }
}

