/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

public class DragonDeathEffect
extends SpellEffect {
    @Override
    protected void loadFromConfig(ConfigurationSection config) {
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        MagicSpells.getVolatileCodeHandler().playDragonDeathEffect(location);
        return null;
    }
}

