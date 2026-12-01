/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerInteractAtEntityEvent
 *  org.bukkit.inventory.EquipmentSlot
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.Util;
import java.util.EnumSet;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerInteractAtEntityEvent;
import org.bukkit.inventory.EquipmentSlot;

public class RightClickEntityListener
extends PassiveListener {
    private final EnumSet<EntityType> entities = EnumSet.noneOf(EntityType.class);

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String s : split = var.replace(" ", "").toUpperCase().split(",")) {
            EntityType type = Util.getEntityType(s);
            if (type == null) continue;
            this.entities.add(type);
        }
    }

    @EventHandler
    @OverridePriority
    public void onRightClickEntity(PlayerInteractAtEntityEvent event) {
        if (!(event.getRightClicked() instanceof LivingEntity)) {
            return;
        }
        LivingEntity entity = (LivingEntity)event.getRightClicked();
        if (event.getHand() != EquipmentSlot.HAND) {
            return;
        }
        if (!this.entities.isEmpty() && !this.entities.contains(entity.getType())) {
            return;
        }
        if (!this.hasSpell((LivingEntity)event.getPlayer())) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)event.getPlayer(), entity);
        if (!this.cancelDefaultAction(casted)) {
            return;
        }
        event.setCancelled(true);
    }
}

