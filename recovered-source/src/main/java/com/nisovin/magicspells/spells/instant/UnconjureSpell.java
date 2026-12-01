/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.InventoryView
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.PlayerInventory
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class UnconjureSpell
extends InstantSpell {
    private final List<String> itemNames = this.getConfigStringList("items", null);
    private List<UnconjuredItem> items;

    public UnconjureSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.items = new ArrayList<UnconjuredItem>();
        if (this.itemNames == null) {
            return;
        }
        for (String itemString : this.itemNames) {
            UnconjuredItem unconjuredItem = new UnconjuredItem(itemString);
            if (unconjuredItem.item == null) {
                MagicSpells.error("UnconjureSpell '" + this.internalName + "' has an invalid item specified: " + itemString);
                continue;
            }
            this.items.add(unconjuredItem);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            PlayerInventory inventory = player.getInventory();
            ItemStack[] contents = new ItemStack[1];
            InventoryView invView = player.getOpenInventory();
            boolean stop = false;
            if (invView.getCursor() != null) {
                contents[0] = invView.getCursor();
                stop = this.filterItems(contents);
                invView.setCursor(contents[0]);
            }
            if (stop) {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            contents = inventory.getContents();
            stop = this.filterItems(contents);
            inventory.setContents(contents);
            if (stop) {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            contents = inventory.getArmorContents();
            this.filterItems(contents);
            inventory.setArmorContents(contents);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private boolean filterItems(ItemStack[] oldItems) {
        boolean stop = false;
        block0: for (UnconjuredItem unconjuredItem : this.items) {
            MagicItemData oldItemData;
            int i;
            MagicItemData unconjuredItemData;
            if (unconjuredItem.item == null || (unconjuredItemData = MagicItems.getMagicItemDataFromItemStack(unconjuredItem.item)) == null) continue;
            if (unconjuredItem.hasSpecialQuantity) {
                for (i = 0; i < oldItems.length; ++i) {
                    if (oldItems[i] == null || (oldItemData = MagicItems.getMagicItemDataFromItemStack(oldItems[i])) == null || !unconjuredItemData.equals(oldItemData) || unconjuredItem.item.getAmount() != oldItems[i].getAmount()) continue;
                    oldItems[i] = null;
                    stop = true;
                    continue block0;
                }
                continue;
            }
            for (i = 0; i < oldItems.length; ++i) {
                if (oldItems[i] == null || (oldItemData = MagicItems.getMagicItemDataFromItemStack(oldItems[i])) == null || !unconjuredItemData.equals(oldItemData)) continue;
                oldItems[i] = null;
            }
        }
        return stop;
    }

    private static class UnconjuredItem {
        ItemStack item;
        boolean hasSpecialQuantity = false;

        public UnconjuredItem(String itemString) {
            String[] splits = itemString.split(" ");
            MagicItem magicItem = MagicItems.getMagicItemFromString(splits[0]);
            if (magicItem == null) {
                return;
            }
            this.item = magicItem.getItemStack();
            if (this.item == null) {
                return;
            }
            if (splits.length == 1) {
                return;
            }
            this.item.setAmount(Integer.parseInt(splits[1]));
            this.hasSpecialQuantity = true;
        }
    }
}

