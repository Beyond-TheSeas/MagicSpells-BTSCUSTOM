/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.Multimap
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.listeners;

import com.google.common.collect.Multimap;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellCastedEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.VariableMod;
import com.nisovin.magicspells.util.managers.VariableManager;
import java.util.Map;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class VariableListener
implements Listener {
    private final VariableManager variableManager = MagicSpells.getVariableManager();

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        this.variableManager.loadPlayerVariables(player.getName(), Util.getUniqueId(player));
        this.variableManager.loadBossBars(player);
        MagicSpells.scheduleDelayedTask(() -> this.variableManager.loadExpBar(player), 10);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (!this.variableManager.getDirtyPlayerVariables().contains(player.getName())) {
            return;
        }
        this.variableManager.savePlayerVariables(player.getName(), Util.getUniqueId(player));
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void variableModsCast(SpellCastEvent event) {
        if (event.getSpellCastState() != Spell.SpellCastState.NORMAL) {
            return;
        }
        Multimap<String, VariableMod> varMods = event.getSpell().getVariableModsCast();
        if (varMods == null || varMods.isEmpty()) {
            return;
        }
        LivingEntity caster = event.getCaster();
        if (!(caster instanceof Player)) {
            return;
        }
        Player player = (Player)caster;
        for (Map.Entry entry : varMods.entries()) {
            VariableMod mod = (VariableMod)entry.getValue();
            if (mod == null) continue;
            String amount = this.variableManager.processVariableMods((String)entry.getKey(), mod, player, player, null);
            MagicSpells.debug(3, "Variable '" + (String)entry.getKey() + "' for player '" + player.getName() + "' modified by " + amount + " as a result of spell cast '" + event.getSpell().getName() + "'");
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void variableModsCasted(SpellCastedEvent event) {
        if (event.getSpellCastState() != Spell.SpellCastState.NORMAL || event.getPostCastAction() == Spell.PostCastAction.ALREADY_HANDLED) {
            return;
        }
        Multimap<String, VariableMod> varMods = event.getSpell().getVariableModsCasted();
        if (varMods == null || varMods.isEmpty()) {
            return;
        }
        LivingEntity caster = event.getCaster();
        if (!(caster instanceof Player)) {
            return;
        }
        Player player = (Player)caster;
        for (Map.Entry entry : varMods.entries()) {
            VariableMod mod = (VariableMod)entry.getValue();
            if (mod == null) continue;
            String amount = this.variableManager.processVariableMods((String)entry.getKey(), mod, player, player, null);
            MagicSpells.debug(3, "Variable '" + (String)entry.getKey() + "' for player '" + player.getName() + "' modified by " + amount + " as a result of spell casted '" + event.getSpell().getName() + "'");
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void variableModsTarget(SpellTargetEvent event) {
        Player target;
        Multimap<String, VariableMod> varMods = event.getSpell().getVariableModsTarget();
        if (varMods == null || varMods.isEmpty()) {
            return;
        }
        LivingEntity caster = event.getCaster();
        if (!(caster instanceof Player)) {
            return;
        }
        Player player = target = event.getTarget() instanceof Player ? (Player)event.getTarget() : null;
        if (target == null) {
            return;
        }
        for (Map.Entry entry : varMods.entries()) {
            VariableMod mod = (VariableMod)entry.getValue();
            if (mod == null) continue;
            String amount = this.variableManager.processVariableMods((String)entry.getKey(), mod, target, (Player)caster, target);
            MagicSpells.debug(3, "Variable '" + (String)entry.getKey() + "' for player '" + target.getName() + "' modified by " + amount + " as a result of spell target from '" + event.getSpell().getName() + "'");
        }
    }
}

