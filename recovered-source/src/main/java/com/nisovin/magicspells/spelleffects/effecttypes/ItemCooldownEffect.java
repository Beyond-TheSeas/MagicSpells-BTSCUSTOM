/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ItemCooldownEffect
extends SpellEffect {
    private ItemStack item;
    private int duration;

    @Override
    protected void loadFromConfig(ConfigurationSection config) {
        MagicItem magicItem = MagicItems.getMagicItemFromString(config.getString("item", "stone"));
        if (magicItem != null) {
            this.item = magicItem.getItemStack();
        }
        this.duration = config.getInt("duration", 20);
    }

    @Override
    protected Runnable playEffectEntity(Entity entity) {
        if (!(entity instanceof Player)) {
            return null;
        }
        if (this.item == null) {
            return null;
        }
        ((Player)entity).setCooldown(this.item.getType(), this.duration);
        return null;
    }
}

