/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 */
package com.nisovin.magicspells.spells.passive.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.PassiveSpell;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;

public abstract class PassiveListener
implements Listener {
    protected PassiveSpell passiveSpell;
    protected EventPriority priority;

    public PassiveSpell getPassiveSpell() {
        return this.passiveSpell;
    }

    public void setPassiveSpell(PassiveSpell passiveSpell) {
        this.passiveSpell = passiveSpell;
    }

    public EventPriority getEventPriority() {
        return this.priority;
    }

    public void setEventPriority(EventPriority priority) {
        this.priority = priority;
    }

    public boolean canTrigger(LivingEntity livingEntity) {
        return this.passiveSpell.getTriggerList().canTarget((Entity)livingEntity, true);
    }

    public boolean canTrigger(LivingEntity livingEntity, boolean ignoreGameMode) {
        return this.passiveSpell.getTriggerList().canTarget((Entity)livingEntity, ignoreGameMode);
    }

    public boolean cancelDefaultAction(boolean casted) {
        if (this.passiveSpell == null) {
            return true;
        }
        if (casted && this.passiveSpell.cancelDefaultAction()) {
            return true;
        }
        return !casted && this.passiveSpell.cancelDefaultActionWhenCastFails();
    }

    public boolean isCancelStateOk(boolean cancelled) {
        if (this.passiveSpell == null) {
            return false;
        }
        if (this.passiveSpell.ignoreCancelled() && cancelled) {
            return false;
        }
        return !this.passiveSpell.requireCancelledEvent() || cancelled;
    }

    public boolean hasSpell(LivingEntity entity) {
        if (entity instanceof Player) {
            return MagicSpells.getSpellbook((Player)entity).hasSpell(this.passiveSpell);
        }
        return true;
    }

    public abstract void initialize(String var1);

    public void turnOff() {
    }

    public boolean equals(Object other) {
        return this == other;
    }
}

