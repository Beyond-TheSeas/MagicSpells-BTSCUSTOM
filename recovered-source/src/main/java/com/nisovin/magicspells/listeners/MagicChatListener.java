/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.AsyncPlayerChatEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 */
package com.nisovin.magicspells.listeners;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class MagicChatListener
implements Listener {
    private final MagicSpells plugin;

    public MagicChatListener(MagicSpells plugin) {
        this.plugin = plugin;
    }

    @EventHandler(ignoreCancelled=true)
    public void onPlayerChat(AsyncPlayerChatEvent event) {
        MagicSpells.scheduleDelayedTask(() -> this.handleIncantation(event.getPlayer(), event.getMessage()), 0);
    }

    @EventHandler(ignoreCancelled=true)
    public void onPlayerCommand(PlayerCommandPreprocessEvent event) {
        boolean casted = this.handleIncantation(event.getPlayer(), event.getMessage());
        if (casted) {
            event.setCancelled(true);
        }
    }

    private boolean handleIncantation(Player player, String message) {
        Spellbook spellbook;
        Spell spell;
        if (message.contains(" ")) {
            String[] split = message.split(" ");
            Spell spell2 = MagicSpells.getIncantations().get(split[0].toLowerCase() + " *");
            if (spell2 != null) {
                Spellbook spellbook2 = MagicSpells.getSpellbook(player);
                if (spellbook2.hasSpell(spell2)) {
                    String[] args2 = new String[split.length - 1];
                    System.arraycopy(split, 1, args2, 0, args2.length);
                    spell2.cast((LivingEntity)player, args2);
                    return true;
                }
                return false;
            }
        }
        if ((spell = MagicSpells.getIncantations().get(message.toLowerCase())) != null && (spellbook = MagicSpells.getSpellbook(player)).hasSpell(spell)) {
            spell.cast((LivingEntity)player);
            return true;
        }
        return false;
    }
}

