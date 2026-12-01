/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.Util;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class TitleEffect
extends SpellEffect {
    private String title;
    private String subtitle;
    private int stay;
    private int fadeIn;
    private int fadeOut;
    private boolean broadcast;

    @Override
    protected void loadFromConfig(ConfigurationSection config) {
        this.title = config.getString("title", "");
        this.subtitle = config.getString("subtitle", "");
        this.stay = config.getInt("stay", 40);
        this.fadeIn = config.getInt("fade-in", 10);
        this.fadeOut = config.getInt("fade-out", 10);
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
        String titleMsg = this.title.isEmpty() ? "" : Util.doVarReplacementAndColorize(player, this.title);
        String subtitleMsg = this.subtitle.isEmpty() ? "" : Util.doVarReplacementAndColorize(player, this.subtitle);
        player.sendTitle(titleMsg, subtitleMsg, this.fadeIn, this.stay, this.fadeOut);
    }
}

