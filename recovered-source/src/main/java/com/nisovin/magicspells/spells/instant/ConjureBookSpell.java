/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Item
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.BookMeta
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BookMeta;
import org.bukkit.inventory.meta.ItemMeta;

public class ConjureBookSpell
extends InstantSpell
implements TargetedLocationSpell {
    private static final Pattern NAME_VARIABLE_PATTERN = Pattern.compile(Pattern.quote("{{name}}"));
    private static final Pattern DISPLAY_NAME_VARIABLE_PATTERN = Pattern.compile(Pattern.quote("{{disp}}"));
    private int pickupDelay = Math.max(this.pickupDelay, 0);
    private final boolean gravity = this.getConfigBoolean("gravity", true);
    private final boolean addToInventory = this.getConfigBoolean("add-to-inventory", true);
    private final ItemStack book;

    public ConjureBookSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        int i;
        String title = this.getConfigString("title", "Book");
        String author = this.getConfigString("author", "Steve");
        List<String> pages = this.getConfigStringList("pages", null);
        List<String> lore = this.getConfigStringList("lore", null);
        this.book = new ItemStack(Material.WRITTEN_BOOK);
        BookMeta meta = (BookMeta)this.book.getItemMeta();
        meta.setTitle(Util.colorize(title));
        meta.setAuthor(Util.colorize(author));
        if (pages != null) {
            for (i = 0; i < pages.size(); ++i) {
                pages.set(i, Util.colorize(pages.get(i)));
            }
            meta.setPages(pages);
        }
        if (lore != null) {
            for (i = 0; i < lore.size(); ++i) {
                lore.set(i, Util.colorize(lore.get(i)));
            }
            meta.setLore(lore);
        }
        this.book.setItemMeta((ItemMeta)meta);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            boolean added = false;
            ItemStack item = this.getBook(player, args2);
            if (this.addToInventory) {
                if (player.getEquipment().getItemInMainHand() == null || BlockUtils.isAir(player.getEquipment().getItemInMainHand().getType())) {
                    player.getEquipment().setItemInMainHand(item);
                    added = true;
                } else {
                    added = Util.addToInventory((Inventory)player.getInventory(), item, false, false);
                }
            }
            if (!added) {
                Item dropped = player.getWorld().dropItem(player.getLocation(), item);
                dropped.setItemStack(item);
                dropped.setPickupDelay(this.pickupDelay);
                dropped.setGravity(this.gravity);
                this.playSpellEffects(EffectPosition.SPECIAL, (Entity)dropped);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        return this.castAtLocation(target, power);
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        ItemStack item = this.book.clone();
        Item dropped = target.getWorld().dropItem(target, item);
        dropped.setItemStack(item);
        dropped.setPickupDelay(this.pickupDelay);
        dropped.setGravity(this.gravity);
        this.playSpellEffects(EffectPosition.SPECIAL, (Entity)dropped);
        return true;
    }

    private ItemStack getBook(Player player, String[] args2) {
        ItemStack item = this.book.clone();
        BookMeta meta = (BookMeta)item.getItemMeta();
        String title = meta.getTitle();
        String author = meta.getAuthor();
        ArrayList<String> lore = null;
        if (meta.getLore() != null) {
            lore = new ArrayList<String>(meta.getLore());
        }
        ArrayList<String> pages = new ArrayList<String>(meta.getPages());
        if (player != null) {
            String playerName = player.getName();
            String playerDisplayName = player.getDisplayName();
            title = ConjureBookSpell.applyVariables(title, playerName, playerDisplayName);
            author = ConjureBookSpell.applyVariables(author, playerName, playerDisplayName);
            if (lore != null && !lore.isEmpty()) {
                for (int l = 0; l < lore.size(); ++l) {
                    lore.set(l, ConjureBookSpell.applyVariables((String)lore.get(l), playerName, playerDisplayName));
                }
            }
            if (pages != null && !pages.isEmpty()) {
                for (int p = 0; p < pages.size(); ++p) {
                    pages.set(p, ConjureBookSpell.applyVariables((String)pages.get(p), playerName, playerDisplayName));
                }
            }
        }
        if (args2 != null) {
            for (int i = 0; i < args2.length; ++i) {
                title = title.replace("{{" + i + "}}", args2[i]);
                author = author.replace("{{" + i + "}}", args2[i]);
                if (lore != null && !lore.isEmpty()) {
                    for (int l = 0; l < lore.size(); ++l) {
                        lore.set(l, ((String)lore.get(l)).replace("{{" + i + "}}", args2[i]));
                    }
                }
                if (pages == null || pages.isEmpty()) continue;
                for (int p = 0; p < pages.size(); ++p) {
                    pages.set(p, ((String)pages.get(p)).replace("{{" + i + "}}", args2[i]));
                }
            }
        }
        meta.setTitle(title);
        meta.setAuthor(author);
        meta.setLore(lore);
        meta.setPages(pages);
        item.setItemMeta((ItemMeta)meta);
        return item;
    }

    private static String applyVariables(String raw, String playerName, String displayName) {
        raw = RegexUtil.replaceAll(NAME_VARIABLE_PATTERN, raw, playerName);
        raw = RegexUtil.replaceAll(DISPLAY_NAME_VARIABLE_PATTERN, raw, displayName);
        return raw;
    }
}

