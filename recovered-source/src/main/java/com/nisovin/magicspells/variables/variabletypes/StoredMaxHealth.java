/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.variables.variabletypes.PlayerVariable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class StoredMaxHealth
extends PlayerVariable {
    public StoredMaxHealth() {
        this.permanent = true;
    }

    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            return Util.getMaxHealth((LivingEntity)p);
        }
        return 20.0;
    }

    @Override
    public void set(String player, double amount) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            Util.setMaxHealth((LivingEntity)p, amount);
        }
    }
}

