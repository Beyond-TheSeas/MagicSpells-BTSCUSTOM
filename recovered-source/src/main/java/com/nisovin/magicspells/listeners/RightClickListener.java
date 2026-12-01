/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.listeners;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.util.CastItem;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;

public class RightClickListener
implements Listener {
    private final MagicSpells plugin;
    private final Map<CastItem, Spell> rightClickCastItems = new HashMap<CastItem, Spell>();
    private final Map<String, Long> lastCast = new HashMap<String, Long>();

    public RightClickListener(MagicSpells plugin) {
        this.plugin = plugin;
        for (Spell spell : MagicSpells.getSpells().values()) {
            CastItem[] items = spell.getRightClickCastItems();
            if (items.length <= 0 || items.length == 1 && items[0] == null) continue;
            for (CastItem item : items) {
                Spell old = this.rightClickCastItems.put(item, spell);
                if (old == null) continue;
                MagicSpells.error("The spell '" + spell.getInternalName() + "' has same right-click-cast-item as '" + old.getInternalName() + "'!");
            }
        }
    }

    public boolean hasRightClickCastItems() {
        return !this.rightClickCastItems.isEmpty();
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }
        if (!event.hasItem()) {
            return;
        }
        ItemStack item = event.getItem();
        if (item == null) {
            return;
        }
        Spell spell = this.rightClickCastItems.get(new CastItem(item));
        if (spell == null) {
            return;
        }
        Player player = event.getPlayer();
        Spellbook spellbook = MagicSpells.getSpellbook(player);
        if (!spellbook.hasSpell(spell) || !spellbook.canCast(spell)) {
            return;
        }
        if (spell.isIgnoringGlobalCooldown()) {
            Long lastCastTime = this.lastCast.get(player.getName());
            if (lastCastTime != null && lastCastTime + (long)MagicSpells.getGlobalCooldown() > System.currentTimeMillis()) {
                return;
            }
            this.lastCast.put(player.getName(), System.currentTimeMillis());
        }
        MagicSpells.scheduleDelayedTask(() -> spell.cast((LivingEntity)player), 0);
        event.setCancelled(true);
    }
}

