/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.SoundCategory
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.Util;
import org.bukkit.SoundCategory;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class SoundPersonalEffect
extends SpellEffect {
    private String sound;
    private float pitch;
    private float volume;
    private SoundCategory category;
    private boolean broadcast;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.sound = config.getString("sound", "entity.llama.spit");
        this.pitch = (float)config.getDouble("pitch", 1.0);
        this.volume = (float)config.getDouble("volume", 1.0);
        this.broadcast = config.getBoolean("broadcast", false);
        try {
            this.category = SoundCategory.valueOf((String)config.getString("category", "master").toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            this.category = SoundCategory.MASTER;
        }
    }

    @Override
    public Runnable playEffectEntity(Entity entity) {
        if (this.broadcast) {
            Util.forEachPlayerOnline(this::send);
        } else if (entity instanceof Player) {
            this.send((Player)entity);
        }
        return null;
    }

    private void send(Player player) {
        player.playSound(player.getLocation(), this.sound, this.category, this.volume, this.pitch);
    }
}

