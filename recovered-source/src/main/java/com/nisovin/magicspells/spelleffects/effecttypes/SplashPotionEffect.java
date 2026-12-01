/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.spelleffects.SpellEffect;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

public class SplashPotionEffect
extends SpellEffect {
    private int pot;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.pot = config.getInt("potion", 0);
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        location.getWorld().playEffect(location, Effect.POTION_BREAK, this.pot);
        return null;
    }
}

