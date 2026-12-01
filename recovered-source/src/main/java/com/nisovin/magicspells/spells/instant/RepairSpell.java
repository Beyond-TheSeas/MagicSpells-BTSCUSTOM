/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import party.folf.magicspells1_12.FDamageable;

public class RepairSpell
extends InstantSpell {
    private static final String REPAIR_SELECTOR_KEY_HELD = "held";
    private static final String REPAIR_SELECTOR_KEY_HOTBAR = "hotbar";
    private static final String REPAIR_SELECTOR_KEY_INVENTORY = "inventory";
    private static final String REPAIR_SELECTOR_KEY_HELMET = "helmet";
    private static final String REPAIR_SELECTOR_KEY_CHESTPLATE = "chestplate";
    private static final String REPAIR_SELECTOR_KEY_LEGGINGS = "leggings";
    private static final String REPAIR_SELECTOR_KEY_BOOTS = "boots";
    private final int repairAmt = this.getConfigInt("repair-amount", 300);
    private final String strNothingToRepair = this.getConfigString("str-nothing-to-repair", "Nothing to repair.");
    private String[] toRepair;
    private Set<Material> ignoreItems;
    private Set<Material> allowedItems;

    public RepairSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        Material mat;
        List<String> toRepairList = this.getConfigStringList("to-repair", null);
        if (toRepairList == null) {
            toRepairList = new ArrayList<String>();
        }
        if (toRepairList.isEmpty()) {
            toRepairList.add(REPAIR_SELECTOR_KEY_HELD);
        }
        Iterator<String> iter = toRepairList.iterator();
        while (iter.hasNext()) {
            String s = iter.next().toLowerCase();
            if (s.equals(REPAIR_SELECTOR_KEY_HELD) || s.equals(REPAIR_SELECTOR_KEY_HOTBAR) || s.equals(REPAIR_SELECTOR_KEY_INVENTORY) || s.equals(REPAIR_SELECTOR_KEY_HELMET) || s.equals(REPAIR_SELECTOR_KEY_CHESTPLATE) || s.equals(REPAIR_SELECTOR_KEY_LEGGINGS) || s.equals(REPAIR_SELECTOR_KEY_BOOTS)) continue;
            MagicSpells.error("RepairSpell '" + this.internalName + "' has defined an invalid to-repair option: " + s);
            iter.remove();
        }
        this.toRepair = new String[toRepairList.size()];
        this.toRepair = toRepairList.toArray(this.toRepair);
        this.ignoreItems = EnumSet.noneOf(Material.class);
        List<String> list = this.getConfigStringList("ignore-items", null);
        if (list != null) {
            for (String s : list) {
                mat = Util.getMaterial(s);
                if (mat == null) continue;
                this.ignoreItems.add(mat);
            }
        }
        if (this.ignoreItems.isEmpty()) {
            this.ignoreItems = null;
        }
        this.allowedItems = EnumSet.noneOf(Material.class);
        list = this.getConfigStringList("allowed-items", null);
        if (list != null) {
            for (String s : list) {
                mat = Util.getMaterial(s);
                if (mat == null) continue;
                this.allowedItems.add(mat);
            }
        }
        if (this.allowedItems.isEmpty()) {
            this.allowedItems = null;
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            boolean repaired = false;
            for (String s : this.toRepair) {
                if (s.equals(REPAIR_SELECTOR_KEY_HELD)) {
                    ItemStack item = player.getInventory().getItemInMainHand();
                    if ((item = this.repair(item)) == null) continue;
                    repaired = true;
                    player.getInventory().setItemInMainHand(item);
                    continue;
                }
                if (s.equals(REPAIR_SELECTOR_KEY_HOTBAR) || s.equals(REPAIR_SELECTOR_KEY_INVENTORY)) {
                    int end;
                    int start;
                    ItemStack[] items = player.getInventory().getContents();
                    if (s.equals(REPAIR_SELECTOR_KEY_HOTBAR)) {
                        start = 0;
                        end = 9;
                    } else {
                        start = 9;
                        end = 36;
                    }
                    for (int i = start; i < end; ++i) {
                        ItemStack item = items[i];
                        if ((item = this.repair(item)) == null) continue;
                        items[i] = item;
                        repaired = true;
                    }
                    player.getInventory().setContents(items);
                    continue;
                }
                if (s.equals(REPAIR_SELECTOR_KEY_HELMET)) {
                    ItemStack item = player.getInventory().getHelmet();
                    if ((item = this.repair(item)) == null) continue;
                    repaired = true;
                    player.getInventory().setHelmet(item);
                    continue;
                }
                if (s.equals(REPAIR_SELECTOR_KEY_CHESTPLATE)) {
                    ItemStack item = player.getInventory().getChestplate();
                    if ((item = this.repair(item)) == null) continue;
                    repaired = true;
                    player.getInventory().setChestplate(item);
                    continue;
                }
                if (s.equals(REPAIR_SELECTOR_KEY_LEGGINGS)) {
                    ItemStack item = player.getInventory().getLeggings();
                    if ((item = this.repair(item)) == null) continue;
                    repaired = true;
                    player.getInventory().setLeggings(item);
                    continue;
                }
                if (!s.equals(REPAIR_SELECTOR_KEY_BOOTS)) continue;
                ItemStack item = player.getInventory().getBoots();
                if ((item = this.repair(item)) == null) continue;
                repaired = true;
                player.getInventory().setBoots(item);
            }
            if (!repaired) {
                this.sendMessage(this.strNothingToRepair, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private ItemStack repair(ItemStack item) {
        if (item == null) {
            return null;
        }
        if (!this.isRepairable(item)) {
            return null;
        }
        FDamageable meta = FDamageable.of(item);
        if (meta.getDamage() > 0) {
            meta.setDamage(this.newDurability(item));
            return item;
        }
        return null;
    }

    private boolean isRepairable(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (!FDamageable.isDamageable(item)) {
            return false;
        }
        if (this.ignoreItems != null && this.ignoreItems.contains(item.getType())) {
            return false;
        }
        return this.allowedItems == null || this.allowedItems.contains(item.getType());
    }

    private int newDurability(ItemStack item) {
        int durability = FDamageable.of(item).getDamage();
        if ((durability -= this.repairAmt) < 0) {
            durability = 0;
        }
        return durability;
    }
}

