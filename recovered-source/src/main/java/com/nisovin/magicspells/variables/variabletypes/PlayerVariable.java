/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.Variable;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;

public class PlayerVariable
extends Variable {
    private final Map<String, Double> map = new HashMap<String, Double>();

    @Override
    public void set(String player, double amount) {
        if (amount > this.maxValue) {
            amount = this.maxValue;
        } else if (amount < this.minValue) {
            amount = this.minValue;
        }
        this.map.put(player, amount);
        if (this.objective != null) {
            this.objective.getScore(PlayerNameUtils.getOfflinePlayer(player)).setScore((int)amount);
        }
    }

    @Override
    public double getValue(String player) {
        return this.map.getOrDefault(player, this.defaultValue);
    }

    @Override
    public void reset(String player) {
        this.map.remove(player);
        if (this.objective != null) {
            this.objective.getScore(Bukkit.getOfflinePlayer((String)player)).setScore((int)this.defaultValue);
        }
    }
}

