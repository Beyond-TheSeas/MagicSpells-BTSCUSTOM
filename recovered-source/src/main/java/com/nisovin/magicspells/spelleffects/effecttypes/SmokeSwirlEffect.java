/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;

public class SmokeSwirlEffect
extends SpellEffect {
    private int interval;
    private int duration = 20;
    private final int[] x = new int[]{1, 1, 0, -1, -1, -1, 0, 1};
    private final int[] z = new int[]{0, 1, 1, 1, 0, -1, -1, -1};
    private final int[] v = new int[]{7, 6, 3, 0, 1, 2, 5, 8};

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.interval = config.getInt("interval", 1);
        this.duration = config.getInt("duration", this.duration);
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        new Animator(location, this.interval, this.duration);
        return null;
    }

    @Override
    public Runnable playEffectEntity(Entity entity) {
        new Animator(entity, this.interval, this.duration);
        return null;
    }

    private class Animator
    implements Runnable {
        private Entity entity;
        private Location location;
        private final int interval;
        private final int animatorDuration;
        private int iteration;
        private final int animatorTaskId;

        Animator(Location location, int interval, int duration) {
            this(interval, duration);
            this.location = location;
        }

        Animator(Entity entity, int interval, int duration) {
            this(interval, duration);
            this.entity = entity;
        }

        Animator(int interval, int duration) {
            this.interval = interval;
            this.animatorDuration = duration;
            this.iteration = 0;
            this.animatorTaskId = MagicSpells.scheduleRepeatingTask(this, 0, interval);
        }

        @Override
        public void run() {
            if (this.iteration * this.interval > this.animatorDuration) {
                MagicSpells.cancelTask(this.animatorTaskId);
                return;
            }
            int i = this.iteration % 8;
            Location loc = this.location != null ? this.location : this.entity.getLocation();
            loc.getWorld().playEffect(loc.clone().add((double)SmokeSwirlEffect.this.x[i], 0.0, (double)SmokeSwirlEffect.this.z[i]), Effect.SMOKE, SmokeSwirlEffect.this.v[i]);
            ++this.iteration;
        }
    }
}

