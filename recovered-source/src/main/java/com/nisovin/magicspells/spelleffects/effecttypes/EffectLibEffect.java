/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.shaded.effectlib.EffectManager;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

public class EffectLibEffect
extends SpellEffect {
    protected ConfigurationSection effectLibSection;
    protected EffectManager manager;
    protected String className;

    @Override
    protected void loadFromConfig(ConfigurationSection config) {
        this.effectLibSection = config.getConfigurationSection("effectlib");
        this.manager = MagicSpells.getEffectManager();
        this.className = this.effectLibSection.getString("class");
    }

    @Override
    protected Runnable playEffectLocation(Location location) {
        this.updateManager();
        this.manager.start(this.className, this.effectLibSection, location);
        return null;
    }

    @Override
    protected Effect playEffectLibLocation(Location location) {
        this.updateManager();
        return this.manager.start(this.className, this.effectLibSection, location);
    }

    protected void updateManager() {
        if (this.manager == null || this.manager.isDisposed()) {
            this.manager = MagicSpells.getEffectManager();
        }
    }
}

