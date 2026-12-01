/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.HashMultimap
 *  com.google.common.collect.Multimap
 *  org.bukkit.Material
 *  org.bukkit.attribute.AttributeModifier$Operation
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.inventory.ItemFlag
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.EnchantmentStorageMeta
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.nisovin.magicspells.util.magicitems;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.handlers.EnchantmentHandler;
import com.nisovin.magicspells.util.AttributeUtil;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.ItemUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.itemreader.BannerHandler;
import com.nisovin.magicspells.util.itemreader.DurabilityHandler;
import com.nisovin.magicspells.util.itemreader.FireworkEffectHandler;
import com.nisovin.magicspells.util.itemreader.FireworkHandler;
import com.nisovin.magicspells.util.itemreader.LeatherArmorHandler;
import com.nisovin.magicspells.util.itemreader.LoreHandler;
import com.nisovin.magicspells.util.itemreader.NameHandler;
import com.nisovin.magicspells.util.itemreader.PotionHandler;
import com.nisovin.magicspells.util.itemreader.RepairableHandler;
import com.nisovin.magicspells.util.itemreader.SkullHandler;
import com.nisovin.magicspells.util.itemreader.WrittenBookHandler;
import com.nisovin.magicspells.util.itemreader.alternative.AlternativeReaderManager;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItemDataParser;
import com.nisovin.magicspells.util.managers.AttributeManager;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.EnchantmentStorageMeta;
import org.bukkit.inventory.meta.ItemMeta;
import party.folf.magicspells1_12.attributes.FAttribute;
import party.folf.magicspells1_12.attributes.FAttributeModifier;
import party.folf.magicspells1_12.attributes.ItemAttributes;

public class MagicItems {
    private static final Map<String, MagicItem> magicItems = new HashMap<String, MagicItem>();

    public static Map<String, MagicItem> getMagicItems() {
        return magicItems;
    }

    public static Collection<String> getMagicItemKeys() {
        return magicItems.keySet();
    }

    public static Collection<MagicItem> getMagicItemValues() {
        return magicItems.values();
    }

    public static MagicItem getMagicItemByInternalName(String internalName) {
        if (!magicItems.containsKey(internalName)) {
            return null;
        }
        if (magicItems.get(internalName) == null) {
            return null;
        }
        return magicItems.get(internalName);
    }

    public static ItemStack getItemByInternalName(String internalName) {
        if (!magicItems.containsKey(internalName)) {
            return null;
        }
        if (magicItems.get(internalName) == null) {
            return null;
        }
        if (magicItems.get(internalName).getItemStack() == null) {
            return null;
        }
        return magicItems.get(internalName).getItemStack().clone();
    }

    public static MagicItemData getMagicItemDataByInternalName(String internalName) {
        if (!magicItems.containsKey(internalName)) {
            return null;
        }
        if (magicItems.get(internalName) == null) {
            return null;
        }
        return magicItems.get(internalName).getMagicItemData();
    }

    public static MagicItemData getMagicItemDataFromItemStack(ItemStack itemStack) {
        MagicItemData data = new MagicItemData();
        if (itemStack == null || BlockUtils.isAir(itemStack.getType())) {
            return null;
        }
        ItemMeta meta = itemStack.getItemMeta();
        data.setType(itemStack.getType());
        data = NameHandler.process(itemStack, data);
        data.setAmount(itemStack.getAmount());
        if (ItemUtil.hasDurability(itemStack.getType())) {
            data = DurabilityHandler.process(itemStack, data);
        }
        data = RepairableHandler.process(itemStack, data);
        data = FireworkHandler.process(itemStack, data);
        data.setUnbreakable(meta.isUnbreakable());
        boolean tooltip = true;
        for (ItemFlag itemFlag : ItemFlag.values()) {
            if (meta.getItemFlags().contains(itemFlag)) continue;
            tooltip = false;
        }
        data.setHideTooltip(tooltip);
        data = LeatherArmorHandler.process(itemStack, data);
        data = PotionHandler.process(itemStack, data);
        data = FireworkEffectHandler.process(itemStack, data);
        data = SkullHandler.process(itemStack, data);
        data = WrittenBookHandler.process(itemStack, data);
        data.setEnchantments(meta.getEnchants());
        ItemAttributes itemAttributes = new ItemAttributes();
        itemAttributes.getFromStack(itemStack);
        data.setAttributes(itemAttributes.getModifiers().isEmpty() ? null : itemAttributes.getModifiers());
        data.setLore(meta.getLore());
        data = BannerHandler.process(itemStack, data);
        return data;
    }

    public static MagicItem getMagicItemFromString(String str) {
        if (str == null) {
            return null;
        }
        if (magicItems.containsKey(str)) {
            return magicItems.get(str);
        }
        MagicItemData itemData = MagicItemDataParser.parseMagicItemData(str);
        if (itemData == null) {
            return null;
        }
        MagicItem magicItem = MagicItems.getMagicItemFromData(itemData);
        return magicItem;
    }

    public static MagicItem getMagicItemFromData(MagicItemData data) {
        if (data == null) {
            return null;
        }
        Material type = data.getType();
        if (type == null) {
            return null;
        }
        ItemStack item = new ItemStack(type, 1, (short)data.getData());
        ItemMeta meta = item.getItemMeta();
        if (data.getAmount() > 0) {
            item.setAmount(data.getAmount());
        }
        if (data.getName() != null) {
            meta = NameHandler.process(meta, data);
        }
        if (data.getLore() != null) {
            meta = LoreHandler.process(meta, data);
        }
        boolean emptyEnchants = false;
        if (data.getEnchantments() != null) {
            for (Enchantment enchant : data.getEnchantments().keySet()) {
                int level = data.getEnchantments().get(enchant);
                if (meta instanceof EnchantmentStorageMeta) {
                    ((EnchantmentStorageMeta)meta).addStoredEnchant(enchant, level, true);
                    continue;
                }
                if (meta == null) continue;
                meta.addEnchant(enchant, level, true);
            }
            if (data.getEnchantments().isEmpty()) {
                emptyEnchants = true;
            }
        }
        meta = LeatherArmorHandler.process(meta, data);
        meta = PotionHandler.process(meta, data);
        meta = SkullHandler.process(meta, data);
        item.setItemMeta(meta);
        item = DurabilityHandler.process_(item, data);
        meta = item.getItemMeta();
        meta = RepairableHandler.process(meta, data);
        meta = WrittenBookHandler.process(meta, data);
        meta = BannerHandler.process(meta, data);
        meta = FireworkEffectHandler.process(meta, data);
        meta = FireworkHandler.process(meta, data);
        if (meta != null) {
            meta.setUnbreakable(data.isUnbreakable());
        }
        if (meta != null && data.isTooltipHidden()) {
            meta.addItemFlags(ItemFlag.values());
        }
        if (emptyEnchants) {
            item = ItemUtil.addFakeEnchantment(item);
        }
        item.setItemMeta(meta);
        AttributeManager attributeManager = MagicSpells.getAttributeManager();
        if (data.getAttributes() != null) {
            for (FAttribute attribute : data.getAttributes().keys()) {
                Collection attributeModifiers = data.getAttributes().get((Object)attribute);
                for (FAttributeModifier modifier : attributeModifiers) {
                    item = attributeManager.addItemAttribute(item, attribute, modifier);
                }
            }
        }
        return new MagicItem(item, data);
    }

    public static MagicItem getMagicItemFromSection(ConfigurationSection section) {
        try {
            if (!section.contains("type")) {
                return null;
            }
            ItemStack item = AlternativeReaderManager.deserialize(section);
            if (item != null) {
                return new MagicItem(item, MagicItems.getMagicItemDataFromItemStack(item));
            }
            MagicItemData itemData = new MagicItemData();
            Material type = Util.getMaterial(section.getString("type"));
            if (type == null) {
                return null;
            }
            item = new ItemStack(type);
            itemData.setType(type);
            ItemMeta meta = item.getItemMeta();
            meta = NameHandler.process(section, meta, itemData);
            meta = LoreHandler.process(section, meta, itemData);
            boolean emptyEnchants = false;
            if (section.contains("enchants") && section.isList("enchants")) {
                List enchants = section.getStringList("enchants");
                for (String enchant : enchants) {
                    String[] data = enchant.split(" ");
                    Enchantment e = EnchantmentHandler.getEnchantment(data[0]);
                    if (e == null) {
                        MagicSpells.error('\'' + data[0] + "' could not be connected to an enchantment");
                        continue;
                    }
                    int level = 0;
                    if (data.length > 1) {
                        try {
                            level = Integer.parseInt(data[1]);
                        }
                        catch (NumberFormatException ex) {
                            DebugHandler.debugNumberFormat(ex);
                        }
                    }
                    if (meta instanceof EnchantmentStorageMeta) {
                        ((EnchantmentStorageMeta)meta).addStoredEnchant(e, level, true);
                        continue;
                    }
                    meta.addEnchant(e, level, true);
                }
                if (enchants.isEmpty()) {
                    emptyEnchants = true;
                }
                if (meta instanceof EnchantmentStorageMeta) {
                    itemData.setEnchantments(((EnchantmentStorageMeta)meta).getStoredEnchants());
                } else {
                    itemData.setEnchantments(meta.getEnchants());
                }
            }
            meta = LeatherArmorHandler.process(section, meta, itemData);
            meta = PotionHandler.process(section, meta, itemData);
            meta = SkullHandler.process(section, meta, itemData);
            item.setItemMeta(meta);
            if (ItemUtil.hasDurability(item.getType())) {
                item = DurabilityHandler.process(section, item, itemData);
            }
            meta = item.getItemMeta();
            meta = RepairableHandler.process(section, meta, itemData);
            meta = WrittenBookHandler.process(section, meta, itemData);
            meta = BannerHandler.process(section, meta, itemData);
            meta = FireworkEffectHandler.process(section, meta, itemData);
            meta = FireworkHandler.process(section, meta, itemData);
            boolean unbreakable = section.getBoolean("unbreakable", false);
            meta.setUnbreakable(unbreakable);
            itemData.setUnbreakable(unbreakable);
            if (section.getBoolean("hide-tooltip", MagicSpells.hideMagicItemTooltips())) {
                meta.addItemFlags(ItemFlag.values());
                itemData.setHideTooltip(true);
            }
            item.setItemMeta(meta);
            if (emptyEnchants) {
                item = ItemUtil.addFakeEnchantment(item);
            }
            AttributeManager attributeManager = MagicSpells.getAttributeManager();
            if (section.contains("attributes") && section.isList("attributes")) {
                List attributes = section.getStringList("attributes");
                HashMultimap itemAttributes = HashMultimap.create();
                for (String str : attributes) {
                    String[] args2 = str.split(" ");
                    if (args2.length < 2) continue;
                    FAttribute attribute = AttributeUtil.AttributeType.getAttribute(args2[0]);
                    double value = Double.parseDouble(args2[1]);
                    AttributeModifier.Operation operation = AttributeUtil.AttributeOperation.ADD_NUMBER.toBukkitOperation();
                    if (args2.length >= 3) {
                        operation = AttributeUtil.AttributeOperation.getOperation(args2[2]);
                    }
                    EquipmentSlot slot = null;
                    if (args2.length >= 4) {
                        try {
                            slot = EquipmentSlot.valueOf((String)args2[3].toUpperCase());
                        }
                        catch (Exception exception) {
                            // empty catch block
                        }
                    }
                    FAttributeModifier modifier = new FAttributeModifier(UUID.randomUUID(), args2[0], value, operation, slot);
                    item = attributeManager.addItemAttribute(item, attribute, modifier);
                    itemAttributes.put((Object)attribute, (Object)modifier);
                }
                itemData.setAttributes((Multimap<FAttribute, FAttributeModifier>)itemAttributes);
            }
            return new MagicItem(item, itemData);
        }
        catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
}

