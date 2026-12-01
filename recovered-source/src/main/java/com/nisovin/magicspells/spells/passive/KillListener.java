/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDeathEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.Util;
import java.util.EnumSet;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDeathEvent;

public class KillListener
extends PassiveListener {
    private final EnumSet<EntityType> types = EnumSet.noneOf(EntityType.class);

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String s : split = var.replace(" ", "").split(",")) {
            EntityType type = Util.getEntityType(s);
            if (type == null) continue;
            this.types.add(type);
        }
    }

    @EventHandler
    @OverridePriority
    public void onDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) {
            return;
        }
        if (!this.hasSpell((LivingEntity)killer)) {
            return;
        }
        if (!this.canTrigger((LivingEntity)killer)) {
            return;
        }
        if (!this.types.isEmpty() && !this.types.contains(event.getEntityType())) {
            return;
        }
        this.passiveSpell.activate((LivingEntity)killer, event.getEntity());
    }
}

