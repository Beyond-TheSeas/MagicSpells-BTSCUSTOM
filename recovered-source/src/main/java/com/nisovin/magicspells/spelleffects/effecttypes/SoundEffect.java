/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.SoundCategory
 *  org.bukkit.World
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.spelleffects.SpellEffect;
import org.bukkit.Location;
import org.bukkit.SoundCategory;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public class SoundEffect
extends SpellEffect {
    private String sound;
    private float pitch;
    private float volume;
    private SoundCategory category;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.sound = config.getString("sound", "entity.llama.spit");
        this.pitch = (float)config.getDouble("pitch", 1.0);
        this.volume = (float)config.getDouble("volume", 1.0);
        try {
            this.category = SoundCategory.valueOf((String)config.getString("category", "master").toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            this.category = SoundCategory.MASTER;
        }
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        World world = location.getWorld();
        if (world == null) {
            return null;
        }
        world.playSound(location, this.sound, this.category, this.volume, this.pitch);
        return null;
    }
}

