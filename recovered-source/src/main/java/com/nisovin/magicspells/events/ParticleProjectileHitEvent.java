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
import com.nisovin.magicspells.util.ProjectileTracker;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.Cancellable;

public class ParticleProjectileHitEvent
extends SpellEvent
implements Cancellable {
    private LivingEntity target;
    private ProjectileTracker tracker;
    private float power;
    private boolean cancelled = false;

    public ParticleProjectileHitEvent(LivingEntity caster, LivingEntity target, ProjectileTracker tracker, Spell spell, float power) {
        super(spell, caster);
        this.target = target;
        this.tracker = tracker;
        this.power = power;
    }

    public ProjectileTracker getTracker() {
        return this.tracker;
    }

    public void setTracker(ProjectileTracker tracker) {
        this.tracker = tracker;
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

    public boolean isCancelled() {
        return this.cancelled;
    }

    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }
}

