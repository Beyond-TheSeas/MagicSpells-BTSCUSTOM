/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import org.bukkit.Location;
import org.bukkit.entity.Player;

public class BedCoordYVariable
extends MetaVariable {
    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null && p.getBedSpawnLocation() != null) {
            return p.getBedSpawnLocation().getY();
        }
        return 0.0;
    }

    @Override
    public void set(String player, double amount) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p == null || p.getBedSpawnLocation() == null) {
            return;
        }
        Location to = p.getBedSpawnLocation();
        to.setY(amount);
        p.setBedSpawnLocation(to, true);
    }
}

