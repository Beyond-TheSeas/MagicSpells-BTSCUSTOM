/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitRunnable
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellUtil;
import com.nisovin.magicspells.util.Util;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitRunnable;

public class AdminTeachSpell
extends CommandSpell {
    public AdminTeachSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        if (args2.length < 2) {
            return false;
        }
        Player targetPlayer = Bukkit.getPlayer((String)args2[0]);
        if (targetPlayer == null) {
            return false;
        }
        Spellbook spellbook = MagicSpells.getSpellbook(targetPlayer);
        if (spellbook == null) {
            return false;
        }
        String[] nodes = Arrays.copyOfRange(args2, 1, args2.length);
        HashSet<String> nodeSet = new HashSet<String>(Arrays.asList(nodes));
        new AdminTeachTask(sender, spellbook, nodeSet).runTaskAsynchronously((Plugin)MagicSpells.plugin);
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        return null;
    }

    private static class AdminTeachTask
    extends BukkitRunnable {
        private final CommandSender sender;
        private final Spellbook spellbook;
        private final Set<String> nodeSet;

        private AdminTeachTask(CommandSender sender, Spellbook spellbook, Set<String> nodeSet) {
            this.sender = sender;
            this.spellbook = spellbook;
            this.nodeSet = nodeSet;
        }

        public void run() {
            Collection<Spell> spellCollection = SpellUtil.getSpellsByPermissionNames(MagicSpells.spells(), this.nodeSet);
            Bukkit.getScheduler().scheduleSyncDelayedTask((Plugin)MagicSpells.plugin, () -> {
                if (this.spellbook.getSpells() == null) {
                    this.sender.sendMessage("Target spellbook was destroyed before changes could be applied.");
                    return;
                }
                Util.forEachOrdered(spellCollection, this.spellbook::addSpell);
                this.spellbook.save();
                this.sender.sendMessage("Spell granting complete");
            });
        }
    }
}

