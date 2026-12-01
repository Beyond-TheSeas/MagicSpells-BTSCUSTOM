/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class AltitudeVariable
extends MetaVariable {
    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p == null) {
            return 0.0;
        }
        World world = p.getWorld();
        Location location = p.getLocation().clone().subtract(0.0, 1.0, 0.0);
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        int highestPoint = world.getHighestBlockYAt(location);
        if (highestPoint < y) {
            return y - highestPoint;
        }
        for (int i = y; i > 0; --i) {
            if (world.getBlockAt(x, i, z).getType().equals((Object)Material.AIR)) continue;
            return y - i;
        }
        return 0.0;
    }
}

