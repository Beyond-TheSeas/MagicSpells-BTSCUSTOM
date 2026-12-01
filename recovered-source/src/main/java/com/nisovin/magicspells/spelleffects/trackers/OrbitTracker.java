/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spelleffects.trackers;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.shaded.effectlib.util.VectorUtils;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.spelleffects.trackers.EffectTracker;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class OrbitTracker
extends EffectTracker
implements Runnable {
    private Vector currentPosition;
    private int repeatingHorizTaskId;
    private int repeatingVertTaskId;
    private float orbRadius;
    private float orbHeight;
    private float xAxis;
    private float yAxis;
    private float zAxis;

    public OrbitTracker(Entity entity, SpellEffect.SpellEffectActiveChecker checker, SpellEffect effect) {
        super(entity, checker, effect);
        this.currentPosition = entity.getLocation().getDirection().setY(0);
        Util.rotateVector(this.currentPosition, effect.getHorizOffset());
        this.orbRadius = effect.getOrbitRadius();
        this.orbHeight = effect.getOrbitYOffset();
        if (effect.getHorizExpandDelay() > 0 && effect.getHorizExpandRadius() != 0.0f) {
            this.repeatingHorizTaskId = MagicSpells.scheduleRepeatingTask(() -> this.orbRadius += effect.getHorizExpandRadius(), effect.getHorizExpandDelay(), effect.getHorizExpandDelay());
        }
        if (effect.getVertExpandDelay() > 0 && effect.getVertExpandRadius() != 0.0f) {
            this.repeatingVertTaskId = MagicSpells.scheduleRepeatingTask(() -> this.orbHeight += effect.getVertExpandRadius(), effect.getVertExpandDelay(), effect.getVertExpandDelay());
        }
    }

    @Override
    public void run() {
        if (!this.entity.isValid() || !this.checker.isActive(this.entity) || this.effect == null) {
            this.stop();
            return;
        }
        this.xAxis += this.effect.getOrbitXAxis();
        this.yAxis += this.effect.getOrbitYAxis();
        this.zAxis += this.effect.getOrbitZAxis();
        Location loc = this.getLocation();
        if (this.entity instanceof LivingEntity && this.effect.getModifiers() != null && !this.effect.getModifiers().check((LivingEntity)this.entity)) {
            return;
        }
        this.effect.playEffect(loc);
    }

    private Location getLocation() {
        Vector perp = this.effect.isCounterClockwise() ? new Vector(this.currentPosition.getZ(), 0.0, -this.currentPosition.getX()) : new Vector(-this.currentPosition.getZ(), 0.0, this.currentPosition.getX());
        this.currentPosition.add(perp.multiply(this.effect.getDistancePerTick())).normalize();
        Vector pos = VectorUtils.rotateVector(this.currentPosition.clone(), this.xAxis, this.yAxis, this.zAxis);
        return this.entity.getLocation().clone().add(0.0, (double)this.orbHeight, 0.0).add(pos.multiply(this.orbRadius)).setDirection(perp);
    }

    @Override
    public void stop() {
        super.stop();
        MagicSpells.cancelTask(this.repeatingHorizTaskId);
        MagicSpells.cancelTask(this.repeatingVertTaskId);
        this.currentPosition = null;
    }
}

