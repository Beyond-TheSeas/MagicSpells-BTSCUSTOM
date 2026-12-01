/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.util.itemreader;

import com.nisovin.magicspells.util.magicitems.MagicItemData;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import party.folf.magicspells1_12.FDamageable;

public class DurabilityHandler {
    private static final String CONFIG_NAME = "durability";

    public static ItemStack process(ConfigurationSection config, ItemStack item, MagicItemData data) {
        if (!FDamageable.isDamageable(item)) {
            return item;
        }
        FDamageable damageableMeta = FDamageable.of(item);
        data.setDurability(damageableMeta.getDamage());
        if (!config.contains(CONFIG_NAME)) {
            return item;
        }
        if (!config.isInt(CONFIG_NAME)) {
            return item;
        }
        int durability = config.getInt(CONFIG_NAME);
        damageableMeta.setDamage(durability);
        data.setDurability(durability);
        return item;
    }

    public static ItemStack process_(ItemStack item, MagicItemData data) {
        if (data == null) {
            return item;
        }
        if (!FDamageable.isDamageable(item)) {
            return item;
        }
        int durability = data.getDurability();
        FDamageable.of(item).setDamage(durability);
        return item;
    }

    public static MagicItemData process(ItemStack itemStack, MagicItemData itemData) {
        if (itemData == null) {
            return null;
        }
        if (itemStack == null) {
            return itemData;
        }
        if (!FDamageable.isDamageable(itemStack)) {
            return itemData;
        }
        int damage = FDamageable.of(itemStack).getDamage();
        itemData.setDurability(damage);
        return itemData;
    }

    public static int getDurability(ItemStack item) {
        if (!FDamageable.isDamageable(item)) {
            return -1;
        }
        return FDamageable.of(item).getDamage();
    }
}

