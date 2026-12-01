/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.effectlib.effect;

import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.shaded.effectlib.EffectManager;
import com.nisovin.magicspells.shaded.effectlib.EffectType;
import com.nisovin.magicspells.shaded.effectlib.util.CustomSound;

public class SoundEffect
extends Effect {
    public CustomSound sound;

    public SoundEffect(EffectManager effectManager) {
        super(effectManager);
        this.type = EffectType.REPEATING;
        this.period = 1;
        this.iterations = 1;
    }

    @Override
    public void onRun() {
        if (this.sound == null) {
            return;
        }
        this.sound.play(this.effectManager.getOwningPlugin(), this.getLocation());
    }
}

