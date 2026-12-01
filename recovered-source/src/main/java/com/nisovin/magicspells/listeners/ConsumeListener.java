/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerItemConsumeEvent
 */
package com.nisovin.magicspells.listeners;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.CastItem;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemConsumeEvent;

public class ConsumeListener
implements Listener {
    private final MagicSpells plugin;
    private final Map<CastItem, Spell> consumeCastItems = new HashMap<CastItem, Spell>();
    private final Map<String, Long> lastCast = new HashMap<String, Long>();

    public ConsumeListener(MagicSpells plugin) {
        this.plugin = plugin;
        for (Spell spell : MagicSpells.getSpells().values()) {
            CastItem[] items;
            for (CastItem item : items = spell.getConsumeCastItems()) {
                Spell old = this.consumeCastItems.put(item, spell);
                if (old == null) continue;
                MagicSpells.error("The spell '" + spell.getInternalName() + "' has same consume-cast-item as '" + old.getInternalName() + "'!");
            }
        }
    }

    public boolean hasConsumeCastItems() {
        return !this.consumeCastItems.isEmpty();
    }

    @EventHandler
    public void onConsume(PlayerItemConsumeEvent event) {
        CastItem castItem = new CastItem(event.getItem());
        Spell spell = this.consumeCastItems.get(castItem);
        if (spell == null) {
            return;
        }
        Player player = event.getPlayer();
        Long lastCastTime = this.lastCast.get(player.getName());
        if (lastCastTime != null && lastCastTime + (long)MagicSpells.getGlobalCooldown() > System.currentTimeMillis()) {
            return;
        }
        this.lastCast.put(player.getName(), System.currentTimeMillis());
        if (MagicSpells.getSpellbook(player).canCast(spell)) {
            Spell.SpellCastResult result = spell.cast((LivingEntity)player);
            if (result.state != Spell.SpellCastState.NORMAL) {
                event.setCancelled(true);
            }
        }
    }
}

