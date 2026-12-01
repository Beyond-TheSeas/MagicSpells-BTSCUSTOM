/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public class VelocityXVariable
extends MetaVariable {
    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p != null) {
            return p.getVelocity().getX();
        }
        return 0.0;
    }

    @Override
    public void set(String player, double amount) {
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p == null) {
            return;
        }
        Vector velocity = p.getVelocity();
        velocity.setX(amount);
        p.setVelocity(velocity);
    }
}

