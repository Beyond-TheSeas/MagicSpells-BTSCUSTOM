/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class PotionEffect
extends SpellEffect {
    private int color = 0xFF0000;
    private int duration;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        String c = config.getString("color", "");
        if (!c.isEmpty()) {
            try {
                this.color = Integer.parseInt(c, 16);
            }
            catch (NumberFormatException e) {
                DebugHandler.debugNumberFormat(e);
            }
        }
        this.duration = config.getInt("duration", 30);
    }

    @Override
    public Runnable playEffectEntity(Entity entity) {
        if (!(entity instanceof LivingEntity)) {
            return null;
        }
        MagicSpells.getVolatileCodeHandler().addPotionGraphicalEffect((LivingEntity)entity, this.color, this.duration);
        return null;
    }
}

