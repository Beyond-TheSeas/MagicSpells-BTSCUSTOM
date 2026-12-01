/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.meta;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.variabletypes.MetaVariable;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class AbsorptionVariable
extends MetaVariable {
    @Override
    public double getValue(String p) {
        Player player = PlayerNameUtils.getPlayerExact(p);
        if (player == null) {
            return 0.0;
        }
        return MagicSpells.getVolatileCodeHandler().getAbsorptionHearts((LivingEntity)player);
    }

    @Override
    public void set(String p, double amount) {
        Player player = PlayerNameUtils.getPlayerExact(p);
        if (player != null) {
            MagicSpells.getVolatileCodeHandler().setAbsorptionHearts((LivingEntity)player, amount);
        }
    }
}

