/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Particle
 */
package com.nisovin.magicspells.shaded.effectlib.effect;

import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.shaded.effectlib.EffectManager;
import com.nisovin.magicspells.shaded.effectlib.EffectType;
import org.bukkit.Particle;

public class ParticleEffect
extends Effect {
    public Particle particle = Particle.VILLAGER_ANGRY;

    public ParticleEffect(EffectManager effectManager) {
        super(effectManager);
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 1;
    }

    @Override
    public void onRun() {
        this.display(this.particle, this.getLocation());
    }
}

