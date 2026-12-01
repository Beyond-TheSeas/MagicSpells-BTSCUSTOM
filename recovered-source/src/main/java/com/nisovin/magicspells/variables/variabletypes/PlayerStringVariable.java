/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.variables.variabletypes.PlayerVariable;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;

public class PlayerStringVariable
extends PlayerVariable {
    private final Map<String, String> data = new HashMap<String, String>();

    @Override
    public void loadExtraData(ConfigurationSection section) {
        super.loadExtraData(section);
        this.defaultStringValue = section.getString("default-value", "");
    }

    @Override
    public String getStringValue(String player) {
        return this.data.getOrDefault(player, this.defaultStringValue);
    }

    @Override
    public void parseAndSet(String player, String textValue) {
        this.data.put(player, textValue);
    }

    @Override
    public void reset(String player) {
        this.data.remove(player);
    }
}

