/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.util.magicitems;

import com.nisovin.magicspells.util.magicitems.MagicItemData;
import org.bukkit.inventory.ItemStack;

public class MagicItem {
    private ItemStack itemStack;
    private MagicItemData magicItemData;

    public MagicItem(ItemStack itemStack, MagicItemData magicItemData) {
        this.itemStack = itemStack;
        this.magicItemData = magicItemData;
    }

    public ItemStack getItemStack() {
        return this.itemStack;
    }

    public MagicItemData getMagicItemData() {
        return this.magicItemData;
    }

    public void setItemStack(ItemStack itemStack) {
        this.itemStack = itemStack;
    }

    public void setMagicItemData(MagicItemData magicItemData) {
        this.magicItemData = magicItemData;
    }

    public MagicItem clone() {
        return new MagicItem(this.itemStack.clone(), this.magicItemData.clone());
    }
}

