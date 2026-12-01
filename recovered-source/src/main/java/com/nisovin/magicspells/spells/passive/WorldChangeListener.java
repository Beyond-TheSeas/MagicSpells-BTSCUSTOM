/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerTeleportEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerTeleportEvent;

public class WorldChangeListener
extends PassiveListener {
    private final Set<String> worldNames = new HashSet<String>();

    @Override
    public void initialize(String var) {
        if (var == null || var.isEmpty()) {
            return;
        }
        for (String worldName : var.split(",")) {
            World world = Bukkit.getWorld((String)worldName);
            if (world == null) continue;
            this.worldNames.add(worldName);
        }
    }

    @EventHandler
    @OverridePriority
    public void onWorldChange(PlayerTeleportEvent event) {
        World worldFrom = event.getFrom().getWorld();
        if (worldFrom == null) {
            return;
        }
        Location locTo = event.getTo();
        if (locTo == null) {
            return;
        }
        World worldTo = locTo.getWorld();
        if (worldTo == null) {
            return;
        }
        if (worldFrom.equals(worldTo)) {
            return;
        }
        if (!this.worldNames.isEmpty() && !this.worldNames.contains(worldTo.getName())) {
            return;
        }
        if (!this.hasSpell((LivingEntity)event.getPlayer())) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)event.getPlayer());
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

