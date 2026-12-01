/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Multimap
 *  org.bukkit.Color
 *  org.bukkit.FireworkEffect
 *  org.bukkit.Material
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.attribute.AttributeModifier$Operation
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionType
 */
package com.nisovin.magicspells.util.magicitems;

import com.google.common.collect.Multimap;
import com.nisovin.magicspells.util.Util;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import org.bukkit.Color;
import org.bukkit.FireworkEffect;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.block.banner.Pattern;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionType;
import party.folf.magicspells1_12.attributes.FAttribute;
import party.folf.magicspells1_12.attributes.FAttributeModifier;

public class MagicItemData {
    private Material type;
    private byte data;
    private String name = null;
    private int amount = 1;
    private int durability = -1;
    private int repairCost;
    private int customModelData = 0;
    private int power;
    private boolean unbreakable;
    private boolean hideTooltip;
    private Color color = null;
    private PotionType potionType = PotionType.UNCRAFTABLE;
    private FireworkEffect fireworkEffect = null;
    private OfflinePlayer skullOwner = null;
    private String title = null;
    private String author = null;
    private String uuid = null;
    private String texture = null;
    private String signature = null;
    private Map<Enchantment, Integer> enchantments = new HashMap<Enchantment, Integer>();
    private Multimap<FAttribute, FAttributeModifier> attributes = null;
    private List<String> lore = null;
    private List<String> pages = null;
    private List<Pattern> patterns = null;
    private List<PotionEffect> potionEffects = null;
    private List<FireworkEffect> fireworkEffects = null;

    public void setData(byte data) {
        this.data = data;
    }

    public void setType(Material type) {
        this.type = type;
    }

    public void setName(String name) {
        if (name != null && name.equals("null")) {
            name = null;
        }
        this.name = name;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void setDurability(int durability) {
        this.durability = durability;
    }

    public void setRepairCost(int repairCost) {
        this.repairCost = repairCost;
    }

    public void setCustomModelData(int customModelData) {
        this.customModelData = customModelData;
    }

    public void setPower(int power) {
        this.power = power;
    }

    public void setUnbreakable(boolean unbreakable) {
        this.unbreakable = unbreakable;
    }

    public void setHideTooltip(boolean hideTooltip) {
        this.hideTooltip = hideTooltip;
    }

    public void setColor(Color color) {
        this.color = color;
    }

    public void setPotionType(PotionType potionType) {
        this.potionType = potionType;
    }

    public void setFireworkEffect(FireworkEffect fireworkEffect) {
        this.fireworkEffect = fireworkEffect;
    }

    public void setSkullOwner(OfflinePlayer skullOwner) {
        this.skullOwner = skullOwner;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public void setUUID(String uuid) {
        this.uuid = uuid;
    }

    public void setTexture(String texture) {
        this.texture = texture;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public void setPotionEffects(List<PotionEffect> potionEffects) {
        this.potionEffects = potionEffects;
    }

    public void setEnchantments(Map<Enchantment, Integer> enchantments) {
        this.enchantments = enchantments;
    }

    public void setAttributes(Multimap<FAttribute, FAttributeModifier> attributes) {
        this.attributes = attributes;
    }

    public void setLore(List<String> lore) {
        this.lore = lore;
    }

    public void setPages(List<String> pages) {
        this.pages = pages;
    }

    public void setPatterns(List<Pattern> patterns) {
        this.patterns = patterns;
    }

    public void setFireworkEffects(List<FireworkEffect> fireworkEffects) {
        this.fireworkEffects = fireworkEffects;
    }

    public Material getType() {
        return this.type;
    }

    public byte getData() {
        return this.data;
    }

    public String getName() {
        return this.name;
    }

    public int getAmount() {
        return this.amount;
    }

    public int getDurability() {
        return this.durability;
    }

    public int getRepairCost() {
        return this.repairCost;
    }

    public int getCustomModelData() {
        return this.customModelData;
    }

    public int getPower() {
        return this.power;
    }

    public boolean isUnbreakable() {
        return this.unbreakable;
    }

    public boolean isTooltipHidden() {
        return this.hideTooltip;
    }

    public Color getColor() {
        return this.color;
    }

    public PotionType getPotionType() {
        return this.potionType;
    }

    public FireworkEffect getFireworkEffect() {
        return this.fireworkEffect;
    }

    public OfflinePlayer getSkullOwner() {
        return this.skullOwner;
    }

    public String getTitle() {
        return this.title;
    }

    public String getAuthor() {
        return this.author;
    }

    public String getUUID() {
        return this.uuid;
    }

    public String getTexture() {
        return this.texture;
    }

    public String getSignature() {
        return this.signature;
    }

    public List<PotionEffect> getPotionEffects() {
        return this.potionEffects;
    }

    public Map<Enchantment, Integer> getEnchantments() {
        return this.enchantments;
    }

    public Multimap<FAttribute, FAttributeModifier> getAttributes() {
        return this.attributes;
    }

    public List<String> getLore() {
        return this.lore;
    }

    public List<String> getPages() {
        return this.pages;
    }

    public List<Pattern> getPatterns() {
        return this.patterns;
    }

    public List<FireworkEffect> getFireworkEffects() {
        return this.fireworkEffects;
    }

    public boolean equals(MagicItemData data) {
        HashMap<Enchantment, Integer> enchants;
        String dataName = data.getName();
        String internalName = this.name;
        if (dataName != null) {
            dataName = Util.decolorize(data.getName());
        }
        if (internalName != null) {
            internalName = Util.decolorize(internalName);
        }
        if ((enchants = new HashMap<Enchantment, Integer>(data.getEnchantments())).containsKey(Enchantment.FROST_WALKER) && (Integer)enchants.get(Enchantment.FROST_WALKER) == 65535) {
            enchants.clear();
        }
        return this.enumEquals(data.getType(), this.type) && data.getData() == this.data && Objects.equals(dataName, internalName) && data.getDurability() == this.durability && data.getRepairCost() == this.repairCost && data.getCustomModelData() == this.customModelData && data.getPower() == this.power && data.isUnbreakable() == this.unbreakable && data.isTooltipHidden() == this.hideTooltip && Objects.equals(data.getColor(), this.color) && this.enumEquals(data.getPotionType(), this.potionType) && this.hasEqualPotionEffects(data.getPotionEffects(), this.potionEffects) && Objects.equals(data.getFireworkEffect(), this.fireworkEffect) && Objects.equals(data.getSkullOwner(), this.skullOwner) && Objects.equals(data.getTitle(), this.title) && Objects.equals(data.getAuthor(), this.author) && Objects.equals(enchants, this.enchantments) && Objects.equals(data.getLore(), this.lore) && Objects.equals(data.getPages(), this.pages) && Objects.equals(data.getPatterns(), this.patterns) && Objects.equals(data.getFireworkEffects(), this.fireworkEffects) && this.hasEqualAttributes(data.getAttributes(), this.attributes);
    }

    private boolean hasEqualPotionEffects(List<PotionEffect> listA, List<PotionEffect> listB) {
        if (listA == null && listB == null) {
            return true;
        }
        if (listA == null && listB != null) {
            return false;
        }
        if (listA != null && listB == null) {
            return false;
        }
        return listA.containsAll(listB) && listB.containsAll(listA);
    }

    private boolean hasEqualAttributes(Multimap<FAttribute, FAttributeModifier> mapA, Multimap<FAttribute, FAttributeModifier> mapB) {
        if (mapA == null && mapB == null) {
            return true;
        }
        if (mapA == null && mapB != null) {
            return false;
        }
        if (mapA != null && mapB == null) {
            return false;
        }
        if (!this.containsAttributes(mapA, mapB)) {
            return false;
        }
        return this.containsAttributes(mapB, mapA);
    }

    public boolean containsAttributes(Multimap<FAttribute, FAttributeModifier> mapA, Multimap<FAttribute, FAttributeModifier> mapB) {
        for (FAttribute attr : mapA.keys()) {
            Collection mods = mapA.get((Object)attr);
            if (!mapB.containsKey((Object)attr)) {
                return false;
            }
            Collection modifiers = mapB.get((Object)attr);
            for (FAttributeModifier modifier : mods) {
                double amount = modifier.getAmount();
                String name = modifier.getName();
                AttributeModifier.Operation operation = modifier.getOperation();
                EquipmentSlot slot = modifier.getSlot();
                boolean correctAttr = false;
                for (FAttributeModifier mod : modifiers) {
                    if (mod.getAmount() != amount) {
                        correctAttr = false;
                        continue;
                    }
                    if (mod.getOperation() != operation) {
                        correctAttr = false;
                        continue;
                    }
                    if (!mod.getName().equals(name)) {
                        correctAttr = false;
                        continue;
                    }
                    if (mod.getSlot() != slot) {
                        correctAttr = false;
                        continue;
                    }
                    correctAttr = true;
                    break;
                }
                if (correctAttr) continue;
                return false;
            }
        }
        return true;
    }

    public boolean enumEquals(Object o, Object object) {
        if (o == null && object == null) {
            return true;
        }
        if (o == null && object != null) {
            return false;
        }
        if (o != null && object == null) {
            return false;
        }
        return o == object;
    }

    public String toString() {
        boolean previous = false;
        StringBuilder output = new StringBuilder();
        if (this.type != null) {
            output.append(this.type.name());
        }
        output.append("{");
        if (this.name != null) {
            output.append("name:'").append(this.name.replaceAll("'", "\\\\'")).append("'");
            previous = true;
        }
        if (this.amount > 1) {
            if (previous) {
                output.append(",");
            }
            output.append("amount:").append(this.amount);
            previous = true;
        }
        if (this.durability > -1) {
            if (previous) {
                output.append(",");
            }
            output.append("durability:").append(this.durability);
            previous = true;
        }
        if (this.customModelData > 0) {
            if (previous) {
                output.append(",");
            }
            output.append("customModelData:").append(this.customModelData);
            previous = true;
        }
        if (this.unbreakable) {
            if (previous) {
                output.append(",");
            }
            output.append("unbreakable:").append(this.unbreakable);
            previous = true;
        }
        if (this.color != null) {
            if (previous) {
                output.append(",");
            }
            String hex = String.format("#%02x%02x%02x", this.color.getRed(), this.color.getGreen(), this.color.getBlue());
            output.append("color:\"").append(hex).append("\"");
            previous = true;
        }
        if (this.potionType != null) {
            if (previous) {
                output.append(",");
            }
            output.append("potion:\"").append(this.potionType.name()).append("\"");
            previous = true;
        }
        if (this.title != null) {
            if (previous) {
                output.append(",");
            }
            output.append("title:\"").append(this.title).append("\"");
            previous = true;
        }
        if (this.author != null) {
            if (previous) {
                output.append(",");
            }
            output.append("author:\"").append(this.author).append("\"");
            previous = true;
        }
        if (this.enchantments != null && !this.enchantments.isEmpty()) {
            if (previous) {
                output.append(",");
            }
            output.append("enchants:{");
            boolean previousEnchantment = false;
            for (Enchantment enchantment : this.enchantments.keySet()) {
                if (previousEnchantment) {
                    output.append(",");
                }
                output.append(enchantment.getName()).append(":").append(this.enchantments.get(enchantment));
                previousEnchantment = true;
            }
            output.append("}");
            previous = true;
        }
        if (this.lore != null && !this.lore.isEmpty()) {
            if (previous) {
                output.append(",");
            }
            output.append("lore:[");
            boolean previousLore = false;
            for (String lore : this.lore) {
                if (previousLore) {
                    output.append(",");
                }
                output.append("\"").append(lore).append("\"");
                previousLore = true;
            }
            output.append("]");
            previous = true;
        }
        output.append("}");
        return output.toString();
    }

    public MagicItemData clone() {
        MagicItemData data = new MagicItemData();
        data.setType(this.type);
        data.setName(this.name);
        data.setAmount(this.amount);
        data.setDurability(this.durability);
        data.setRepairCost(this.repairCost);
        data.setCustomModelData(this.customModelData);
        data.setPower(this.power);
        data.setUnbreakable(this.unbreakable);
        data.setHideTooltip(this.hideTooltip);
        data.setColor(this.color);
        data.setPotionType(this.potionType);
        data.setFireworkEffect(this.fireworkEffect);
        data.setSkullOwner(this.skullOwner);
        data.setTitle(this.title);
        data.setAuthor(this.author);
        data.setUUID(this.uuid);
        data.setTexture(this.texture);
        data.setSignature(this.signature);
        data.setEnchantments(this.enchantments);
        data.setAttributes(this.attributes);
        data.setLore(this.lore);
        data.setPages(this.pages);
        data.setPatterns(this.patterns);
        data.setPotionEffects(this.potionEffects);
        data.setFireworkEffects(this.fireworkEffects);
        return data;
    }
}

