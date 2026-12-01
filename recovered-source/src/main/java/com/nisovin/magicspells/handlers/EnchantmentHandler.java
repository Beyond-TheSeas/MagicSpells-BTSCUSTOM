/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.enchantments.Enchantment
 */
package com.nisovin.magicspells.handlers;

import org.bukkit.enchantments.Enchantment;

public class EnchantmentHandler {
    public static Enchantment getEnchantment(String name) {
        return Enchantment.getByName((String)name.toUpperCase());
    }
}

