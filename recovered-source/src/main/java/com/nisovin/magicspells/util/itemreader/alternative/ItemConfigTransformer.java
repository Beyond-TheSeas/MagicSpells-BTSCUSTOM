/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.util.itemreader.alternative;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;

public interface ItemConfigTransformer {
    public ItemStack deserialize(ConfigurationSection var1);

    public ConfigurationSection serialize(ItemStack var1);

    public String getReaderKey();
}

