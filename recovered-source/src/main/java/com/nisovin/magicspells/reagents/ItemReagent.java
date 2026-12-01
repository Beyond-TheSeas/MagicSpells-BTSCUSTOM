/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.reagents;

import com.nisovin.magicspells.reagents.Reagent;
import org.bukkit.entity.Player;

public class ItemReagent
extends Reagent {
    @Override
    public boolean has(Player player, int amount) {
        return false;
    }

    @Override
    public boolean remove(Player player, int amount) {
        return false;
    }
}

