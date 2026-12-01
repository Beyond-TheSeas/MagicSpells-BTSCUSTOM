/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.DyeColor
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Sheep
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerShearEntityEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.EnumSet;
import org.bukkit.DyeColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Sheep;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerShearEntityEvent;

public class SheepShearListener
extends PassiveListener {
    private final EnumSet<DyeColor> dyeColors = EnumSet.noneOf(DyeColor.class);

    @Override
    public void initialize(String var) {
        if (var == null || var.isEmpty()) {
            return;
        }
        try {
            DyeColor color = DyeColor.valueOf((String)var.toUpperCase());
            this.dyeColors.add(color);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    @EventHandler
    @OverridePriority
    public void onSheepShear(PlayerShearEntityEvent event) {
        if (!(event.getEntity() instanceof Sheep)) {
            return;
        }
        Sheep sheep = (Sheep)event.getEntity();
        Player pl = event.getPlayer();
        if (!this.hasSpell((LivingEntity)pl)) {
            return;
        }
        if (!this.dyeColors.isEmpty() && !this.dyeColors.contains(sheep.getColor())) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)pl);
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

