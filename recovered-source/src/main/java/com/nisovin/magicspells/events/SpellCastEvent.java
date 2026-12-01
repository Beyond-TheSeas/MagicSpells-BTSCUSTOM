/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.Cancellable
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellEvent;
import com.nisovin.magicspells.util.SpellReagents;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;

public class SpellCastEvent
extends SpellEvent
implements Cancellable {
    private Spell.SpellCastState state;
    private boolean stateChanged;
    private float cooldown;
    private SpellReagents reagents;
    private boolean reagentsChanged;
    private float power;
    private int castTime;
    private final String[] args;
    private boolean cancelled = false;

    public SpellCastEvent(Spell spell, LivingEntity caster, Spell.SpellCastState state, float power, String[] args2, float cooldown, SpellReagents reagents, int castTime) {
        super(spell, caster);
        this.state = state;
        this.cooldown = cooldown;
        this.reagents = reagents;
        this.power = power;
        this.castTime = castTime;
        this.args = args2;
        this.stateChanged = false;
        this.reagentsChanged = false;
    }

    public Spell.SpellCastState getSpellCastState() {
        return this.state;
    }

    public void setSpellCastState(Spell.SpellCastState state) {
        this.state = state;
        this.stateChanged = true;
    }

    public boolean hasSpellCastStateChanged() {
        return this.stateChanged;
    }

    public float getCooldown() {
        return this.cooldown;
    }

    public void setCooldown(float cooldown) {
        this.cooldown = cooldown;
    }

    public SpellReagents getReagents() {
        return this.reagents;
    }

    public void setReagents(SpellReagents reagents) {
        this.reagents = reagents;
        this.reagentsChanged = true;
    }

    public boolean haveReagentsChanged() {
        return this.reagentsChanged;
    }

    public void setReagentsChanged(boolean reagentsChanged) {
        this.reagentsChanged = reagentsChanged;
    }

    public float getPower() {
        return this.power;
    }

    public void setPower(float power) {
        this.power = power;
    }

    public void increasePower(float power) {
        this.power *= power;
    }

    public int getCastTime() {
        return this.castTime;
    }

    public void setCastTime(int castTime) {
        this.castTime = castTime;
    }

    public String[] getSpellArgs() {
        return this.args;
    }

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}

