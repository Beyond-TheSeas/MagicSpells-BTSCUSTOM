/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.reagents;

import com.nisovin.magicspells.reagents.Reagent;
import java.util.Map;
import org.bukkit.entity.Player;

public class ReagentList {
    private Map<Reagent, Integer> reagents;

    public boolean has(Player player) {
        for (Map.Entry<Reagent, Integer> entry : this.reagents.entrySet()) {
            if (entry.getKey().has(player, entry.getValue())) continue;
            return false;
        }
        return true;
    }

    public void remove(Player player) {
        for (Map.Entry<Reagent, Integer> entry : this.reagents.entrySet()) {
            entry.getKey().remove(player, entry.getValue());
        }
    }

    public void multiply(float num) {
        for (Reagent reagent : this.reagents.keySet()) {
            int amount = this.reagents.get(reagent);
            this.reagents.put(reagent, Math.round((float)amount * num));
        }
    }
}

