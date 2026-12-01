/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spelleffects.trackers;

import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.spelleffects.trackers.EffectTracker;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class BuffTracker
extends EffectTracker
implements Runnable {
    public BuffTracker(Entity entity, SpellEffect.SpellEffectActiveChecker checker, SpellEffect effect) {
        super(entity, checker, effect);
    }

    @Override
    public void run() {
        if (!this.entity.isValid() || !this.checker.isActive(this.entity) || this.effect == null) {
            this.stop();
            return;
        }
        if (this.entity instanceof LivingEntity && this.effect.getModifiers() != null && !this.effect.getModifiers().check((LivingEntity)this.entity)) {
            return;
        }
        this.effect.playEffect(this.entity);
    }

    @Override
    public void stop() {
        super.stop();
    }
}

