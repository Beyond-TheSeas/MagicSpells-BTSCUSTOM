/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import org.bukkit.Bukkit;

public class PlayersOnlineVariable
extends MetaVariable {
    @Override
    public double getValue(String player) {
        return Bukkit.getServer().getOnlinePlayers().size();
    }
}

