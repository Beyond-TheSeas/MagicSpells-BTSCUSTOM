/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.event.inventory.InventoryType
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.InventoryView
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.SpellReagents;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;

public class InventoryUtil {
    private static final String SERIALIZATION_KEY_SIZE = "size";
    private static final String SERIALIZATION_KEY_TYPE = "type";
    private static final String SERIALIZATION_KEY_TITLE = "title";
    private static final String SERIALIZATION_KEY_CONTENTS = "contents";

    public static Map<Object, Object> serializeInventoryContents(Inventory inv, InventoryView view) {
        HashMap<Object, Object> ret = new HashMap<Object, Object>();
        ItemStack[] contents = inv.getContents();
        String inventoryType = inv.getType().name();
        int size = inv.getSize();
        String title = view.getTitle();
        Map<Object, Object> serializedContents = InventoryUtil.createContentsMap(contents);
        ret.put(SERIALIZATION_KEY_SIZE, size);
        ret.put(SERIALIZATION_KEY_TYPE, inventoryType);
        ret.put(SERIALIZATION_KEY_TITLE, title);
        ret.put(SERIALIZATION_KEY_CONTENTS, serializedContents);
        return ret;
    }

    private static Map<Object, Object> createContentsMap(ItemStack[] items) {
        HashMap<Object, Object> serialized = new HashMap<Object, Object>();
        int maxSlot = items.length - 1;
        for (int currentSlot = 0; currentSlot <= maxSlot; ++currentSlot) {
            ItemStack currentItem = items[currentSlot];
            if (currentItem == null) continue;
            serialized.put(currentSlot, currentItem.serialize());
        }
        return serialized;
    }

    public static Inventory deserializeInventory(Map<Object, Object> serialized) {
        String strInventoryType = (String)serialized.get(SERIALIZATION_KEY_TYPE);
        int inventorySize = (Integer)serialized.get(SERIALIZATION_KEY_SIZE);
        String title = (String)serialized.get(SERIALIZATION_KEY_TITLE);
        Inventory ret = strInventoryType.equals(InventoryType.CHEST.name()) ? Bukkit.createInventory(null, (int)inventorySize, (String)title) : Bukkit.createInventory(null, (InventoryType)InventoryType.valueOf((String)strInventoryType), (String)title);
        Map serializedItems = (Map)serialized.get(SERIALIZATION_KEY_CONTENTS);
        ret.setContents(InventoryUtil.deserializeContentsMap(serializedItems, inventorySize));
        return ret;
    }

    private static ItemStack[] deserializeContentsMap(Map<Object, Object> contents, int size) {
        ItemStack[] ret = new ItemStack[size];
        if (contents == null) {
            return ret;
        }
        for (int i = 0; i < size; ++i) {
            Map serializedStack = (Map)contents.get(i);
            if (serializedStack == null) continue;
            ret[i] = ItemStack.deserialize((Map)serializedStack);
        }
        return ret;
    }

    public static boolean isNothing(ItemStack itemStack) {
        if (itemStack == null) {
            return true;
        }
        if (BlockUtils.isAir(itemStack.getType())) {
            return true;
        }
        return itemStack.getAmount() == 0;
    }

    public static boolean inventoryContains(EntityEquipment entityEquipment, SpellReagents.ReagentItem item) {
        if (entityEquipment == null) {
            return false;
        }
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item.getItemStack());
        if (itemData == null) {
            return false;
        }
        int count = 0;
        ItemStack[] armorContents = entityEquipment.getArmorContents();
        ItemStack mainHand = entityEquipment.getItemInMainHand();
        ItemStack offHand = entityEquipment.getItemInOffHand();
        ItemStack[] equipment = new ItemStack[6];
        System.arraycopy(armorContents, 0, equipment, 0, 4);
        equipment[4] = mainHand;
        equipment[5] = offHand;
        for (ItemStack itemInside : equipment) {
            MagicItemData magicItemData = MagicItems.getMagicItemDataFromItemStack(itemInside);
            if (magicItemData == null || itemInside == null) continue;
            if (magicItemData.equals(itemData)) {
                count += itemInside.getAmount();
            }
            if (count < item.getAmount()) continue;
            return true;
        }
        return false;
    }

    public static boolean inventoryContains(Inventory inventory, SpellReagents.ReagentItem item) {
        ItemStack[] items;
        if (inventory == null) {
            return false;
        }
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item.getItemStack());
        if (itemData == null) {
            return false;
        }
        int count = 0;
        for (ItemStack itemStack : items = inventory.getContents()) {
            MagicItemData magicItemData;
            if (itemStack == null || (magicItemData = MagicItems.getMagicItemDataFromItemStack(itemStack)) == null) continue;
            if (magicItemData.equals(itemData)) {
                count += itemStack.getAmount();
            }
            if (count < item.getAmount()) continue;
            return true;
        }
        return false;
    }

    public static ItemStack[] getEquipmentItems(EntityEquipment entityEquipment) {
        ItemStack[] armorContents = entityEquipment.getArmorContents();
        ItemStack mainHand = entityEquipment.getItemInMainHand();
        ItemStack offHand = entityEquipment.getItemInOffHand();
        ItemStack[] equipment = new ItemStack[6];
        System.arraycopy(armorContents, 0, equipment, 0, 4);
        equipment[4] = mainHand;
        equipment[5] = offHand;
        return equipment;
    }
}

