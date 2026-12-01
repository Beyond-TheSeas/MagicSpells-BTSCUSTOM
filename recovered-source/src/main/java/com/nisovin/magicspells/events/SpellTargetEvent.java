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
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;

public class SpellTargetEvent
extends SpellEvent
implements Cancellable {
    private LivingEntity target;
    private float power;
    private boolean cancelled = false;

    public SpellTargetEvent(Spell spell, LivingEntity caster, LivingEntity target, float power) {
        super(spell, caster);
        this.target = target;
        this.power = power;
    }

    public LivingEntity getTarget() {
        return this.target;
    }

    public void setTarget(LivingEntity target) {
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

