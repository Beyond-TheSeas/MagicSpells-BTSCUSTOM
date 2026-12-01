/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.variabletypes.PlayerVariable;
import org.bukkit.entity.Player;

public class StoredHealthScale
extends PlayerVariable {
    public StoredHealthScale() {
        this.permanent = true;
    }

    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            return p.getHealthScale();
        }
        return 0.0;
    }

    @Override
    public void set(String player, double amount) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            p.setHealthScale(amount);
        }
    }
}

