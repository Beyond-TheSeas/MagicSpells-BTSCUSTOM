/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.PlayerInventory
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;

public class OffhandCooldownSpell
extends InstantSpell {
    private final List<Player> players = new ArrayList<Player>();
    private MagicItemData itemData;
    private ItemStack item;
    private Spell spellToCheck;
    private final String spellToCheckName;

    public OffhandCooldownSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        MagicItem magicItem;
        if (this.isConfigString("item")) {
            MagicItem magicItem2 = MagicItems.getMagicItemFromString(this.getConfigString("item", "stone"));
            if (magicItem2 != null) {
                this.item = magicItem2.getItemStack();
                this.itemData = magicItem2.getMagicItemData();
            }
        } else if (this.isConfigSection("item") && (magicItem = MagicItems.getMagicItemFromSection(this.getConfigSection("item"))) != null) {
            this.item = magicItem.getItemStack();
            this.itemData = magicItem.getMagicItemData();
        }
        this.spellToCheckName = this.getConfigString("spell", "");
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellToCheck = MagicSpells.getSpellByInternalName(this.spellToCheckName);
        if (this.spellToCheck != null && this.item != null) {
            MagicSpells.scheduleRepeatingTask(() -> {
                Iterator<Player> iter = this.players.iterator();
                while (iter.hasNext()) {
                    PlayerInventory playerInventory;
                    ItemStack off;
                    Player p = iter.next();
                    if (!p.isValid()) {
                        iter.remove();
                        continue;
                    }
                    float cd = this.spellToCheck.getCooldown((LivingEntity)p);
                    int amt = 1;
                    if (cd > 0.0f) {
                        amt = (int)Math.ceil(cd);
                    }
                    if ((off = (playerInventory = p.getInventory()).getItemInOffHand()) == null || !off.isSimilar(this.item)) {
                        playerInventory.setItemInOffHand(this.item.clone());
                    }
                    playerInventory.getItemInOffHand().setAmount(amt);
                }
            }, 20, 20);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            this.players.add((Player)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

