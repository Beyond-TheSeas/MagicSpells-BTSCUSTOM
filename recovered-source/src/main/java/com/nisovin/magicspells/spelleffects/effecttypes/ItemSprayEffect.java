/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Item
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.Util;
import java.util.Arrays;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class ItemSprayEffect
extends SpellEffect {
    private Material material;
    private String materialName;
    private ItemStack itemStack;
    private int amount;
    private int duration;
    private float force;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.materialName = config.getString("type", "");
        this.material = Util.getMaterial(this.materialName);
        this.amount = config.getInt("amount", 15);
        this.duration = config.getInt("duration", 10);
        this.force = (float)config.getDouble("force", 1.0);
        if (this.material != null && this.material.isItem()) {
            this.itemStack = new ItemStack(this.material);
            this.itemStack.setAmount(this.amount);
        }
        if (this.material == null) {
            this.itemStack = null;
            MagicSpells.error("Wrong type defined! '" + this.materialName + "'");
        }
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        if (this.itemStack == null) {
            return null;
        }
        Random rand = new Random();
        Location loc = location.clone().add(0.0, 1.0, 0.0);
        Item[] items = new Item[this.amount];
        for (int i = 0; i < this.amount; ++i) {
            items[i] = loc.getWorld().dropItem(loc, this.itemStack);
            items[i].setVelocity(new Vector((rand.nextDouble() - 0.5) * (double)this.force, (rand.nextDouble() - 0.5) * (double)this.force, (rand.nextDouble() - 0.5) * (double)this.force));
            items[i].setPickupDelay(this.duration << 1);
        }
        MagicSpells.scheduleDelayedTask(() -> Arrays.stream(items).forEach(Entity::remove), this.duration);
        return null;
    }
}

