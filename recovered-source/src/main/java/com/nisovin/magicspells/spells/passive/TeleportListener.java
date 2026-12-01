/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerTeleportEvent
 *  org.bukkit.event.player.PlayerTeleportEvent$TeleportCause
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.EnumSet;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerTeleportEvent;

public class TeleportListener
extends PassiveListener {
    private final EnumSet<PlayerTeleportEvent.TeleportCause> teleportCauses = EnumSet.noneOf(PlayerTeleportEvent.TeleportCause.class);

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        block0: for (String s : split = var.replace(" ", "").split(",")) {
            s = s.trim().replace("_", "");
            for (PlayerTeleportEvent.TeleportCause cause : PlayerTeleportEvent.TeleportCause.values()) {
                if (!cause.name().replace("_", "").equalsIgnoreCase(s)) continue;
                this.teleportCauses.add(cause);
                continue block0;
            }
        }
    }

    @EventHandler
    @OverridePriority
    public void onTeleport(PlayerTeleportEvent event) {
        if (!this.teleportCauses.isEmpty() && !this.teleportCauses.contains(event.getCause())) {
            return;
        }
        Player player = event.getPlayer();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (!this.isCancelStateOk(event.isCancelled())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)player);
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

