/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.DyeColor
 *  org.bukkit.block.banner.Pattern
 *  org.bukkit.block.banner.PatternType
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.BannerMeta
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.nisovin.magicspells.util.itemreader;

import com.nisovin.magicspells.util.magicitems.MagicItemData;
import java.util.List;
import org.bukkit.DyeColor;
import org.bukkit.block.banner.Pattern;
import org.bukkit.block.banner.PatternType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BannerMeta;
import org.bukkit.inventory.meta.ItemMeta;

public class BannerHandler {
    private static final String CONFIG_NAME = "patterns";

    public static ItemMeta process(ConfigurationSection config, ItemMeta meta, MagicItemData data) {
        if (!(meta instanceof BannerMeta)) {
            return meta;
        }
        if (!config.contains(CONFIG_NAME)) {
            return meta;
        }
        if (!config.isList(CONFIG_NAME)) {
            return meta;
        }
        BannerMeta bannerMeta = (BannerMeta)meta;
        List strPatterns = config.getStringList(CONFIG_NAME);
        for (String str : strPatterns) {
            String[] args2 = str.split(" ");
            if (args2.length < 2) continue;
            PatternType patternType = PatternType.getByIdentifier((String)args2[0].toLowerCase());
            if (patternType == null) {
                patternType = PatternType.valueOf((String)args2[0].toUpperCase());
            }
            if (patternType == null) continue;
            DyeColor dyeColor = DyeColor.valueOf((String)args2[1].toUpperCase());
            if (dyeColor == null) {
                dyeColor = DyeColor.WHITE;
            }
            Pattern pattern = new Pattern(dyeColor, patternType);
            bannerMeta.addPattern(pattern);
        }
        if (!bannerMeta.getPatterns().isEmpty()) {
            data.setPatterns(bannerMeta.getPatterns());
        }
        return bannerMeta;
    }

    public static ItemMeta process(ItemMeta meta, MagicItemData data) {
        if (data == null) {
            return meta;
        }
        if (!(meta instanceof BannerMeta)) {
            return meta;
        }
        BannerMeta bannerMeta = (BannerMeta)meta;
        if (data.getPatterns() == null) {
            return meta;
        }
        ((BannerMeta)meta).setPatterns(data.getPatterns());
        return bannerMeta;
    }

    public static MagicItemData process(ItemStack itemStack, MagicItemData data) {
        if (data == null) {
            return null;
        }
        if (itemStack == null) {
            return data;
        }
        if (!(itemStack.getItemMeta() instanceof BannerMeta)) {
            return data;
        }
        BannerMeta meta = (BannerMeta)itemStack.getItemMeta();
        if (!meta.getPatterns().isEmpty()) {
            data.setPatterns(meta.getPatterns());
        }
        return data;
    }
}

