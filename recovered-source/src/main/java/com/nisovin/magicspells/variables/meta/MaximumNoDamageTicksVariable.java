/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import org.bukkit.entity.Player;

public class MaximumNoDamageTicksVariable
extends MetaVariable {
    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            return p.getMaximumNoDamageTicks();
        }
        return 0.0;
    }

    @Override
    public void set(String player, double amount) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            p.setMaximumNoDamageTicks((int)amount);
        }
    }
}

