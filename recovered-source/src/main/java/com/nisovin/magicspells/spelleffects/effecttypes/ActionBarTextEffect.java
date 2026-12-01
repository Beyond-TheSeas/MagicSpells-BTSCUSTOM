/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.Util;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class ActionBarTextEffect
extends SpellEffect {
    private String message;
    private boolean broadcast;

    @Override
    protected void loadFromConfig(ConfigurationSection config) {
        this.message = config.getString("message", "");
        this.broadcast = config.getBoolean("broadcast", false);
    }

    @Override
    protected Runnable playEffectEntity(Entity entity) {
        if (this.broadcast) {
            Util.forEachPlayerOnline(this::send);
        } else if (entity instanceof Player) {
            this.send((Player)entity);
        }
        return null;
    }

    private void send(Player player) {
        String msg = Util.doVarReplacementAndColorize(player, this.message);
        MagicSpells.getVolatileCodeHandler().sendActionBarMessage(player, msg);
    }
}

