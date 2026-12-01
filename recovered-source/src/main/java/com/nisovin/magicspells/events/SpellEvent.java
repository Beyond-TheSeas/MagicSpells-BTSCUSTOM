/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.Event
 *  org.bukkit.event.HandlerList
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.IMagicSpellsCompatEvent;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public abstract class SpellEvent
extends Event
implements IMagicSpellsCompatEvent {
    protected static final HandlerList handlers = new HandlerList();
    protected Spell spell;
    protected LivingEntity caster;

    public SpellEvent(Spell spell, LivingEntity caster) {
        this.spell = spell;
        this.caster = caster;
    }

    public Spell getSpell() {
        return this.spell;
    }

    public LivingEntity getCaster() {
        return this.caster;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}

