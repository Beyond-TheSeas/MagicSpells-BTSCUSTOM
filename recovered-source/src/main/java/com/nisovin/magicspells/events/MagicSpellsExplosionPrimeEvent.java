/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Explosive
 *  org.bukkit.event.entity.ExplosionPrimeEvent
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.events.IMagicSpellsCompatEvent;
import org.bukkit.entity.Explosive;
import org.bukkit.event.entity.ExplosionPrimeEvent;

public class MagicSpellsExplosionPrimeEvent
extends ExplosionPrimeEvent
implements IMagicSpellsCompatEvent {
    public MagicSpellsExplosionPrimeEvent(Explosive explosive) {
        super(explosive);
    }
}

