/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.spelleffects.effecttypes.EffectLibEffect;
import org.bukkit.entity.Entity;

public class EffectLibEntityEffect
extends EffectLibEffect {
    @Override
    protected Runnable playEffectEntity(Entity e) {
        this.updateManager();
        return this.manager.start(this.className, this.effectLibSection, e);
    }
}

