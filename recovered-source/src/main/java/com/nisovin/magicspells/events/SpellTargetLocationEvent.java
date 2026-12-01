/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.Cancellable
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellEvent;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;

public class SpellTargetLocationEvent
extends SpellEvent
implements Cancellable {
    private Location target;
    private float power;
    private boolean cancelled = false;

    public SpellTargetLocationEvent(Spell spell, LivingEntity caster, Location target, float power) {
        super(spell, caster);
        this.target = target;
        this.power = power;
    }

    public Location getTargetLocation() {
        return this.target;
    }

    public void setTargetLocation(Location target) {
        this.target = target;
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

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}

