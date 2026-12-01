/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.events.SpellForgetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class ForgetSpell
extends CommandSpell {
    private final boolean allowSelfForget = this.getConfigBoolean("allow-self-forget", true);
    private final String strUsage = this.getConfigString("str-usage", "Usage: /cast forget <target> <spell>");
    private final String strNoSpell = this.getConfigString("str-no-spell", "You do not know a spell by that name.");
    private final String strNoTarget = this.getConfigString("str-no-target", "No such player.");
    private final String strResetSelf = this.getConfigString("str-reset-self", "You have forgotten all of your spells.");
    private final String strDoesntKnow = this.getConfigString("str-doesnt-know", "That person does not know that spell.");
    private final String strCastTarget = this.getConfigString("str-cast-target", "%a has made you forget the %s spell.");
    private final String strResetTarget = this.getConfigString("str-reset-target", "You have reset %t's spellbook.");
    private final String strCastSelfTarget = this.getConfigString("str-cast-self-target", "You have forgotten the %s spell.");

    public ForgetSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player target;
            Player player = (Player)livingEntity;
            if (args2 == null || args2.length == 0 || args2.length > 2) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spellbook casterSpellbook = MagicSpells.getSpellbook(player);
            if (args2.length == 1 && this.allowSelfForget) {
                target = player;
            } else if (args2.length == 2 && casterSpellbook.hasAdvancedPerm("forget")) {
                List players = MagicSpells.plugin.getServer().matchPlayer(args2[0]);
                if (players.size() != 1) {
                    this.sendMessage(this.strNoTarget, (LivingEntity)player, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
                target = (Player)players.get(0);
            } else {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            String spellName = args2.length == 1 ? args2[0] : args2[1];
            boolean all = false;
            Spell spell = null;
            if (spellName.equals("*")) {
                all = true;
            } else {
                spell = MagicSpells.getSpellByInGameName(spellName);
            }
            if (spell == null && !all) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!all && !casterSpellbook.hasSpell(spell)) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spellbook targetSpellbook = MagicSpells.getSpellbook(target);
            if (targetSpellbook == null || !all && !targetSpellbook.hasSpell(spell)) {
                this.sendMessage(this.strDoesntKnow, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!all) {
                targetSpellbook.removeSpell(spell);
                targetSpellbook.save();
                if (!player.equals(target)) {
                    this.sendMessage(this.strCastTarget, (LivingEntity)target, args2, "%a", player.getDisplayName(), "%s", spell.getName(), "%t", target.getDisplayName());
                    this.sendMessage(this.strCastSelf, (LivingEntity)player, args2, "%a", player.getDisplayName(), "%s", spell.getName(), "%t", target.getDisplayName());
                    this.playSpellEffects((Entity)player, (Entity)target);
                } else {
                    this.sendMessage(this.strCastSelfTarget, (LivingEntity)player, args2, "%s", spell.getName());
                    this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
                }
                return Spell.PostCastAction.NO_MESSAGES;
            }
            targetSpellbook.removeAllSpells();
            targetSpellbook.save();
            if (!player.equals(target)) {
                this.sendMessage(this.strResetTarget, (LivingEntity)player, args2, "%t", target.getDisplayName());
                this.playSpellEffects((Entity)player, (Entity)target);
            } else {
                this.sendMessage(this.strResetSelf, (LivingEntity)player, args2);
                this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
            }
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        if (args2 == null || args2.length != 2) {
            sender.sendMessage(this.strUsage);
            return false;
        }
        Player target = PlayerNameUtils.getPlayer(args2[0]);
        if (target == null) {
            sender.sendMessage(this.strNoTarget);
            return false;
        }
        Spell spell = null;
        boolean all = false;
        if (args2[1].equals("*")) {
            all = true;
        } else {
            spell = MagicSpells.getSpellByInGameName(args2[1]);
        }
        if (spell == null && !all) {
            sender.sendMessage(this.strNoSpell);
            return false;
        }
        Spellbook targetSpellbook = MagicSpells.getSpellbook(target);
        if (targetSpellbook == null || !all && !targetSpellbook.hasSpell(spell)) {
            sender.sendMessage(this.strDoesntKnow);
            return false;
        }
        SpellForgetEvent forgetEvent = new SpellForgetEvent(spell, target);
        EventUtil.call(forgetEvent);
        if (forgetEvent.isCancelled()) {
            return false;
        }
        if (!all) {
            targetSpellbook.removeSpell(spell);
            targetSpellbook.save();
            this.sendMessage(this.strCastTarget, (LivingEntity)target, args2, "%a", this.getConsoleName(), "%s", spell.getName(), "%t", target.getDisplayName());
            sender.sendMessage(this.formatMessage(this.strCastSelf, "%a", this.getConsoleName(), "%s", spell.getName(), "%t", target.getDisplayName()));
        } else {
            targetSpellbook.removeAllSpells();
            targetSpellbook.save();
            sender.sendMessage(this.formatMessage(this.strResetTarget, "%t", target.getDisplayName()));
        }
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        String[] args2 = Util.splitParams(partial);
        if (args2.length == 1) {
            ArrayList<String> options = new ArrayList<String>();
            List<String> players = this.tabCompletePlayerName(sender, args2[0]);
            List<String> spells = this.tabCompleteSpellName(sender, args2[0]);
            if (players != null) {
                options.addAll(players);
            }
            if (spells != null) {
                options.addAll(spells);
            }
            if (!options.isEmpty()) {
                return options;
            }
        }
        if (args2.length == 2) {
            return this.tabCompleteSpellName(sender, args2[1]);
        }
        return null;
    }
}

