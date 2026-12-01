/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Player
 *  org.bukkit.event.player.PlayerTeleportEvent$TeleportCause
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerTeleportEvent;

public class CoordZVariable
extends MetaVariable {
    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            return p.getLocation().getZ();
        }
        return 0.0;
    }

    @Override
    public void set(String player, double amount) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p == null) {
            return;
        }
        Location to = p.getLocation();
        to.setZ(amount);
        p.teleport(to, PlayerTeleportEvent.TeleportCause.PLUGIN);
    }
}

