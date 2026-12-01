/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.handlers.EnchantmentHandler;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

public class EnchantSpell
extends InstantSpell {
    private final Map<Enchantment, Integer> enchantments = new HashMap<Enchantment, Integer>();
    private final boolean safeEnchants;

    public EnchantSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> enchantmentList = this.getConfigStringList("enchantments", null);
        this.safeEnchants = this.getConfigBoolean("safe-enchants", true);
        if (enchantmentList != null && !enchantmentList.isEmpty()) {
            for (String string : enchantmentList) {
                Enchantment enchant = null;
                int level = 1;
                String[] str = string.split(" ");
                if (str[0] != null) {
                    enchant = EnchantmentHandler.getEnchantment(str[0]);
                }
                if (str.length > 1 && str[1] != null) {
                    level = Integer.parseInt(str[1]);
                }
                if (enchant == null) continue;
                this.enchantments.put(enchant, level);
            }
        } else {
            MagicSpells.error("EnchantSpell '" + this.internalName + "' has invalid enchantments defined!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        ItemStack targetItem = livingEntity.getEquipment().getItemInMainHand();
        if (targetItem == null) {
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        this.enchant(targetItem);
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private void enchant(ItemStack item) {
        for (Enchantment e : this.enchantments.keySet()) {
            this.enchant(item, e, this.enchantments.get(e));
        }
    }

    private void enchant(ItemStack item, Enchantment enchant, int level) {
        if (!enchant.canEnchantItem(item)) {
            return;
        }
        if (this.safeEnchants && level > enchant.getMaxLevel()) {
            level = enchant.getMaxLevel();
        }
        if (level <= 0) {
            item.removeEnchantment(enchant);
        } else if (this.safeEnchants) {
            item.addEnchantment(enchant, level);
        } else {
            item.addUnsafeEnchantment(enchant, level);
        }
    }
}

