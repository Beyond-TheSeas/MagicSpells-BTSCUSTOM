/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerChangedWorldEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.listeners;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spellbook;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class MagicPlayerListener
implements Listener {
    private final MagicSpells plugin;

    public MagicPlayerListener(MagicSpells plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.LOWEST)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        Spellbook spellbook = new Spellbook(player, this.plugin);
        MagicSpells.getSpellbooks().put(player.getName(), spellbook);
        if (MagicSpells.getManaHandler() != null) {
            MagicSpells.getManaHandler().createManaBar(player);
        }
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Spellbook spellbook = MagicSpells.getSpellbooks().remove(event.getPlayer().getName());
        if (spellbook != null) {
            spellbook.destroy();
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onPlayerChangeWorld(PlayerChangedWorldEvent event) {
        if (!MagicSpells.arePlayerSpellsSeparatedPerWorld()) {
            return;
        }
        Player player = event.getPlayer();
        MagicSpells.debug(2, "Player '" + player.getName() + "' changed from world '" + event.getFrom().getName() + "' to '" + player.getWorld().getName() + "', reloading spells");
        MagicSpells.getSpellbook(player).reload();
    }
}

