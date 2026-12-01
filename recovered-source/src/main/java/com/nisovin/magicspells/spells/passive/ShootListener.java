/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityShootBowEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityShootBowEvent;

public class ShootListener
extends PassiveListener {
    @Override
    public void initialize(String var) {
    }

    @EventHandler
    @OverridePriority
    public void onShoot(EntityShootBowEvent event) {
        LivingEntity shooter = event.getEntity();
        if (!this.hasSpell(shooter)) {
            return;
        }
        if (!this.canTrigger(shooter)) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate(shooter, event.getForce());
        if (!this.cancelDefaultAction(casted)) {
            return;
        }
        event.setCancelled(true);
        event.getProjectile().remove();
    }
}

