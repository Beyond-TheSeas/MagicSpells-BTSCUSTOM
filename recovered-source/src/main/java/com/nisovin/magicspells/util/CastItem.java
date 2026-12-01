/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.Material
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.potion.PotionType
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.ItemUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.itemreader.DurabilityHandler;
import com.nisovin.magicspells.util.itemreader.LeatherArmorHandler;
import com.nisovin.magicspells.util.itemreader.PotionHandler;
import com.nisovin.magicspells.util.itemreader.WrittenBookHandler;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.List;
import java.util.Map;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionType;

public class CastItem {
    private Material type = null;
    private byte data = 0;
    private String name = null;
    private int amount = 0;
    private int durability = -1;
    private int customModelData = 0;
    private boolean unbreakable = false;
    private Color color = null;
    private PotionType potionType = null;
    private String title = null;
    private String author = null;
    private Map<Enchantment, Integer> enchants = null;
    private List<String> lore = null;

    public CastItem() {
    }

    public CastItem(ItemStack item) {
        if (item == null) {
            throw new NullPointerException("itemStack");
        }
        ItemMeta meta = item.getItemMeta();
        this.type = item.getType();
        if (this.isTypeValid()) {
            if (MagicSpells.ignoreCastItemNames()) {
                this.name = !meta.hasDisplayName() || meta.getDisplayName().isEmpty() ? null : (MagicSpells.ignoreCastItemNameColors() ? Util.decolorize(meta.getDisplayName()) : meta.getDisplayName());
            }
            if (MagicSpells.ignoreCastItemData()) {
                this.data = item.getData().getData();
            }
            if (MagicSpells.ignoreCastItemAmount()) {
                this.amount = item.getAmount();
            }
            if (MagicSpells.ignoreCastItemDurability(this.type) && ItemUtil.hasDurability(this.type)) {
                this.durability = DurabilityHandler.getDurability(item);
            }
            if (MagicSpells.ignoreCastItemCustomModelData()) {
                this.customModelData = MagicSpells.getVolatileCodeHandler().getCustomModelData(meta);
            }
            if (MagicSpells.ignoreCastItemBreakability()) {
                this.unbreakable = meta.isUnbreakable();
            }
            if (MagicSpells.ignoreCastItemColor()) {
                this.color = LeatherArmorHandler.getColor(meta);
            }
            if (MagicSpells.ignoreCastItemPotionType()) {
                this.potionType = PotionHandler.getPotionType(meta);
            }
            if (MagicSpells.ignoreCastItemTitle()) {
                this.title = WrittenBookHandler.getTitle(meta);
            }
            if (MagicSpells.ignoreCastItemAuthor()) {
                this.author = WrittenBookHandler.getAuthor(meta);
            }
            if (MagicSpells.ignoreCastItemEnchants()) {
                this.enchants = meta.getEnchants();
            }
            if (MagicSpells.ignoreCastItemLore()) {
                this.lore = meta.getLore();
            }
        }
    }

    public CastItem(String string) {
        MagicItem magicItem = MagicItems.getMagicItemFromString(string);
        if (magicItem != null && magicItem.getMagicItemData() != null) {
            MagicItemData data = magicItem.getMagicItemData();
            this.type = data.getType();
            if (this.isTypeValid()) {
                if (MagicSpells.ignoreCastItemNames() && data.getName() != null) {
                    this.name = MagicSpells.ignoreCastItemNameColors() ? Util.decolorize(data.getName()) : Util.colorize(data.getName());
                }
                if (MagicSpells.ignoreCastItemData()) {
                    this.data = data.getData();
                }
                if (MagicSpells.ignoreCastItemAmount()) {
                    this.amount = data.getAmount();
                }
                if (MagicSpells.ignoreCastItemDurability(this.type) && ItemUtil.hasDurability(this.type)) {
                    this.durability = data.getDurability();
                }
                if (MagicSpells.ignoreCastItemCustomModelData()) {
                    this.customModelData = data.getCustomModelData();
                }
                if (MagicSpells.ignoreCastItemBreakability()) {
                    this.unbreakable = data.isUnbreakable();
                }
                if (MagicSpells.ignoreCastItemColor()) {
                    this.color = data.getColor();
                }
                if (MagicSpells.ignoreCastItemPotionType()) {
                    this.potionType = data.getPotionType();
                }
                if (MagicSpells.ignoreCastItemTitle()) {
                    this.title = data.getTitle();
                }
                if (MagicSpells.ignoreCastItemAuthor()) {
                    this.author = data.getAuthor();
                }
                if (MagicSpells.ignoreCastItemEnchants()) {
                    this.enchants = data.getEnchantments();
                }
                if (MagicSpells.ignoreCastItemLore()) {
                    this.lore = data.getLore();
                }
            }
        }
    }

    public boolean isTypeValid() {
        return this.type != null && !BlockUtils.isAir(this.type);
    }

    public Material getType() {
        return this.type;
    }

    public boolean equals(Object o) {
        if (o instanceof CastItem) {
            return this.equalsCastItem((CastItem)o);
        }
        if (o instanceof ItemStack) {
            return this.equalsCastItem(new CastItem((ItemStack)o));
        }
        return false;
    }

    public boolean equalsCastItem(CastItem i) {
        if (i == null) {
            return false;
        }
        if (i.type != this.type) {
            return false;
        }
        if (i.durability != this.durability) {
            return false;
        }
        if (MagicSpells.ignoreCastItemData()) {
            return this.objectEquals(i.data, this.data);
        }
        if (MagicSpells.ignoreCastItemNames()) {
            return this.objectEquals(i.name, this.name);
        }
        if (MagicSpells.ignoreCastItemCustomModelData()) {
            return i.customModelData == this.customModelData;
        }
        if (MagicSpells.ignoreCastItemBreakability()) {
            return i.unbreakable == this.unbreakable;
        }
        if (MagicSpells.ignoreCastItemColor()) {
            return this.objectEquals(i.color, this.color);
        }
        if (MagicSpells.ignoreCastItemPotionType()) {
            return i.potionType == this.potionType;
        }
        if (MagicSpells.ignoreCastItemTitle()) {
            return this.objectEquals(i.title, this.title);
        }
        if (MagicSpells.ignoreCastItemAuthor()) {
            return this.objectEquals(i.author, this.author);
        }
        if (MagicSpells.ignoreCastItemEnchants()) {
            return this.objectEquals(i.enchants, this.enchants);
        }
        if (MagicSpells.ignoreCastItemLore()) {
            return this.objectEquals(i.lore, this.lore);
        }
        return true;
    }

    public boolean objectEquals(Object o, Object object) {
        if (o == null && object == null) {
            return true;
        }
        if (o == null && object != null) {
            return false;
        }
        if (o != null && object == null) {
            return false;
        }
        return o.equals(object);
    }

    public int hashCode() {
        return this.toString().hashCode();
    }

    public String toString() {
        if (this.type == null) {
            return "";
        }
        MagicItemData data = new MagicItemData();
        data.setType(this.type);
        data.setData(this.data);
        data.setName(this.name);
        data.setAmount(this.amount);
        data.setDurability(this.durability);
        data.setCustomModelData(this.customModelData);
        data.setUnbreakable(this.unbreakable);
        data.setColor(this.color);
        data.setPotionType(this.potionType);
        data.setTitle(this.title);
        data.setAuthor(this.author);
        data.setEnchantments(this.enchants);
        data.setLore(this.lore);
        return data.toString();
    }
}

