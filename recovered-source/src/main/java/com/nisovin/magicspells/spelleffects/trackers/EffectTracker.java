/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 */
package com.nisovin.magicspells.spelleffects.trackers;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.spells.BuffSpell;
import org.bukkit.entity.Entity;

public class EffectTracker
implements Runnable {
    protected Entity entity;
    protected BuffSpell buffSpell;
    protected SpellEffect effect;
    protected SpellEffect.SpellEffectActiveChecker checker;
    protected int effectTrackerTaskId;

    public EffectTracker(Entity entity, SpellEffect.SpellEffectActiveChecker checker, SpellEffect effect) {
        this.entity = entity;
        this.checker = checker;
        this.effect = effect;
        this.effectTrackerTaskId = MagicSpells.scheduleRepeatingTask(this, 0, effect.getEffectInterval());
    }

    public Entity getEntity() {
        return this.entity;
    }

    public BuffSpell getBuffSpell() {
        return this.buffSpell;
    }

    public SpellEffect getEffect() {
        return this.effect;
    }

    public SpellEffect.SpellEffectActiveChecker getChecker() {
        return this.checker;
    }

    public int getEffectTrackerTaskId() {
        return this.effectTrackerTaskId;
    }

    public void setBuffSpell(BuffSpell spell) {
        this.buffSpell = spell;
    }

    @Override
    public void run() {
    }

    public void stop() {
        MagicSpells.cancelTask(this.effectTrackerTaskId);
        this.entity = null;
    }

    public void unregister() {
        if (this.buffSpell != null) {
            this.buffSpell.getEffectTrackers().remove(this);
        }
    }
}

