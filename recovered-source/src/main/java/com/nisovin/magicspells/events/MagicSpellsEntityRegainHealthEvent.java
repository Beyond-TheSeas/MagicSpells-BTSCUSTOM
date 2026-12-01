/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.event.entity.EntityRegainHealthEvent
 *  org.bukkit.event.entity.EntityRegainHealthEvent$RegainReason
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.events.IMagicSpellsCompatEvent;
import org.bukkit.entity.Entity;
import org.bukkit.event.entity.EntityRegainHealthEvent;

public class MagicSpellsEntityRegainHealthEvent
extends EntityRegainHealthEvent
implements IMagicSpellsCompatEvent {
    public MagicSpellsEntityRegainHealthEvent(Entity entity, double amount, EntityRegainHealthEvent.RegainReason regainReason) {
        super(entity, amount, regainReason);
    }
}

