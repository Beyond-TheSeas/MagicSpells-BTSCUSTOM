/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class MaxHealthVariable
extends MetaVariable {
    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            return Util.getMaxHealth((LivingEntity)p);
        }
        return 0.0;
    }

    @Override
    public void set(String player, double amount) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            Util.setMaxHealth((LivingEntity)p, amount);
        }
    }
}

