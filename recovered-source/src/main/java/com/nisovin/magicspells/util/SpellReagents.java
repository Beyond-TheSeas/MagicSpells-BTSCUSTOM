/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.util;

import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import org.bukkit.inventory.ItemStack;

public class SpellReagents {
    private Set<ReagentItem> items;
    private int mana;
    private int health;
    private int hunger;
    private int experience;
    private int levels;
    private int durability;
    private float money;
    private Map<String, Double> variables;

    public SpellReagents() {
        this.items = null;
        this.mana = 0;
        this.health = 0;
        this.hunger = 0;
        this.experience = 0;
        this.levels = 0;
        this.money = 0.0f;
        this.variables = null;
    }

    public SpellReagents(SpellReagents other) {
        if (other.items != null) {
            this.items = new HashSet<ReagentItem>();
            other.items.forEach(item -> this.items.add(item.clone()));
        }
        this.mana = other.mana;
        this.health = other.health;
        this.hunger = other.hunger;
        this.experience = other.experience;
        this.levels = other.levels;
        this.money = other.money;
        if (other.variables != null) {
            this.variables = new HashMap<String, Double>();
            this.variables.putAll(other.variables);
        }
    }

    public Set<ReagentItem> getItems() {
        return this.items;
    }

    public ReagentItem[] getItemsAsArray() {
        if (this.items == null || this.items.isEmpty()) {
            return null;
        }
        ReagentItem[] arr = new ReagentItem[this.items.size()];
        arr = this.items.toArray(arr);
        return arr;
    }

    public void setItems(Collection<ReagentItem> newItems) {
        this.items = newItems == null || newItems.isEmpty() ? null : new HashSet<ReagentItem>(newItems);
    }

    public void setItems(ReagentItem[] newItems) {
        this.items = newItems == null || newItems.length == 0 ? null : new HashSet<ReagentItem>(Arrays.asList(newItems));
    }

    public void addItem(ReagentItem item) {
        if (this.items == null) {
            this.items = new HashSet<ReagentItem>();
        }
        this.items.add(item);
    }

    public int getMana() {
        return this.mana;
    }

    public void setMana(int newMana) {
        this.mana = newMana;
    }

    public int getHealth() {
        return this.health;
    }

    public void setHealth(int newHealth) {
        this.health = newHealth;
    }

    public int getHunger() {
        return this.hunger;
    }

    public void setHunger(int newHunger) {
        this.hunger = newHunger;
    }

    public int getExperience() {
        return this.experience;
    }

    public void setExperience(int newExperience) {
        this.experience = newExperience;
    }

    public int getLevels() {
        return this.levels;
    }

    public void setLevels(int newLevels) {
        this.levels = newLevels;
    }

    public int getDurability() {
        return this.durability;
    }

    public void setDurability(int newDurability) {
        this.durability = newDurability;
    }

    public float getMoney() {
        return this.money;
    }

    public void setMoney(float newMoney) {
        this.money = newMoney;
    }

    public Map<String, Double> getVariables() {
        return this.variables;
    }

    public void addVariable(String var, double val) {
        if (this.variables == null) {
            this.variables = new HashMap<String, Double>();
        }
        this.variables.put(var, val);
    }

    public void setVariables(Map<String, Double> newVariables) {
        if (newVariables == null || newVariables.isEmpty()) {
            this.variables = null;
        } else {
            this.variables = new HashMap<String, Double>();
            this.variables.putAll(newVariables);
        }
    }

    public SpellReagents clone() {
        SpellReagents other = new SpellReagents();
        if (this.items != null) {
            other.items = new HashSet<ReagentItem>();
            for (ReagentItem reagentItem : this.items) {
                other.items.add(reagentItem.clone());
            }
        }
        other.mana = this.mana;
        other.health = this.health;
        other.hunger = this.hunger;
        other.experience = this.experience;
        other.levels = this.levels;
        other.durability = this.durability;
        other.money = this.money;
        if (this.variables != null) {
            other.variables = new HashMap<String, Double>();
            for (Map.Entry entry : this.variables.entrySet()) {
                other.variables.put((String)entry.getKey(), (Double)entry.getValue());
            }
        }
        return other;
    }

    public SpellReagents multiply(float x) {
        SpellReagents other = new SpellReagents();
        if (this.items != null) {
            other.items = new HashSet<ReagentItem>();
            for (ReagentItem reagentItem : this.items) {
                ReagentItem i = reagentItem.clone();
                i.setAmount(Math.round((float)i.getAmount() * x));
                other.items.add(i);
            }
        }
        other.mana = Math.round((float)this.mana * x);
        other.health = Math.round((float)this.health * x);
        other.hunger = Math.round((float)this.hunger * x);
        other.experience = Math.round((float)this.experience * x);
        other.levels = Math.round((float)this.levels * x);
        other.durability = Math.round((float)this.durability * x);
        other.money = this.money * x;
        if (this.variables != null) {
            other.variables = new HashMap<String, Double>();
            for (Map.Entry entry : this.variables.entrySet()) {
                other.variables.put((String)entry.getKey(), (Double)entry.getValue() * (double)x);
            }
        }
        return other;
    }

    public String toString() {
        return "SpellReagents:[items=" + this.items + ",mana=" + this.mana + ",health=" + this.health + ",hunger=" + this.hunger + ",experience=" + this.experience + ",levels=" + this.levels + ",durability=" + this.durability + ",money=" + this.money + ",variables=" + this.variables + ']';
    }

    public static class ReagentItem {
        private ItemStack itemStack;
        private int amount;

        public ReagentItem(ItemStack itemStack, int amount) {
            this.itemStack = itemStack;
            this.amount = amount;
        }

        public void setItemStack(ItemStack itemStack) {
            this.itemStack = itemStack;
        }

        public void setAmount(int amount) {
            this.amount = amount;
        }

        public ItemStack getItemStack() {
            return this.itemStack;
        }

        public int getAmount() {
            return this.amount;
        }

        public ReagentItem clone() {
            return new ReagentItem(this.itemStack, this.amount);
        }
    }
}

