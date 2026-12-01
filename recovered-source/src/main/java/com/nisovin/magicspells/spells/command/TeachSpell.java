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
import com.nisovin.magicspells.events.SpellLearnEvent;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class TeachSpell
extends CommandSpell {
    private final boolean requireKnownSpell = this.getConfigBoolean("require-known-spell", true);
    private final String strUsage = this.getConfigString("str-usage", "Usage: /cast teach <target> <spell>");
    private final String strNoSpell = this.getConfigString("str-no-spell", "You do not know a spell by that name.");
    private final String strNoTarget = this.getConfigString("str-no-target", "No such player.");
    private final String strCantTeach = this.getConfigString("str-cant-teach", "You can't teach that spell.");
    private final String strCantLearn = this.getConfigString("str-cant-learn", "That person cannot learn that spell.");
    private final String strCastTarget = this.getConfigString("str-cast-target", "%a has taught you the %s spell.");
    private final String strAlreadyKnown = this.getConfigString("str-already-known", "That person already knows that spell.");

    public TeachSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2 == null || args2.length != 2) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            List players = MagicSpells.plugin.getServer().matchPlayer(args2[0]);
            if (players.size() != 1) {
                this.sendMessage(this.strNoTarget, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spell spell = MagicSpells.getSpellByInGameName(args2[1]);
            Player target = (Player)players.get(0);
            if (spell == null) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            if (spellbook == null || !spellbook.hasSpell(spell) && this.requireKnownSpell) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (spellbook.canTeach(spell)) {
                this.sendMessage(this.strCantTeach, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spellbook targetSpellbook = MagicSpells.getSpellbook(target);
            if (targetSpellbook == null || !targetSpellbook.canLearn(spell)) {
                this.sendMessage(this.strCantLearn, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (targetSpellbook.hasSpell(spell)) {
                this.sendMessage(this.strAlreadyKnown, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            boolean cancelled = this.callEvent(spell, target, player);
            if (cancelled) {
                this.sendMessage(this.strCantLearn, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            targetSpellbook.addSpell(spell);
            targetSpellbook.save();
            this.sendMessage(this.strCastTarget, (LivingEntity)target, args2, "%a", player.getDisplayName(), "%s", spell.getName(), "%t", target.getDisplayName());
            this.sendMessage(this.strCastSelf, (LivingEntity)player, args2, "%a", player.getDisplayName(), "%s", spell.getName(), "%t", target.getDisplayName());
            this.playSpellEffects((Entity)player, (Entity)target);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        if (args2 == null || args2.length != 2) {
            sender.sendMessage(this.strUsage);
            return true;
        }
        List players = MagicSpells.plugin.getServer().matchPlayer(args2[0]);
        if (players.size() != 1) {
            sender.sendMessage(this.strNoTarget);
            return true;
        }
        Spell spell = MagicSpells.getSpellByInGameName(args2[1]);
        if (spell == null) {
            sender.sendMessage(this.strNoSpell);
            return true;
        }
        Spellbook targetSpellbook = MagicSpells.getSpellbook((Player)players.get(0));
        if (targetSpellbook == null || !targetSpellbook.canLearn(spell)) {
            sender.sendMessage(this.strCantLearn);
            return true;
        }
        if (targetSpellbook.hasSpell(spell)) {
            sender.sendMessage(this.strAlreadyKnown);
            return true;
        }
        boolean cancelled = this.callEvent(spell, (Player)players.get(0), sender);
        if (cancelled) {
            sender.sendMessage(this.strCantLearn);
            return true;
        }
        targetSpellbook.addSpell(spell);
        targetSpellbook.save();
        this.sendMessage(this.strCastTarget, (LivingEntity)players.get(0), args2, "%a", this.getConsoleName(), "%s", spell.getName(), "%t", ((Player)players.get(0)).getDisplayName());
        sender.sendMessage(this.formatMessage(this.strCastSelf, "%a", this.getConsoleName(), "%s", spell.getName(), "%t", ((Player)players.get(0)).getDisplayName()));
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        String[] args2 = Util.splitParams(partial);
        if (args2.length == 1) {
            return this.tabCompletePlayerName(sender, args2[0]);
        }
        if (args2.length == 2) {
            return this.tabCompleteSpellName(sender, args2[1]);
        }
        return null;
    }

    private boolean callEvent(Spell spell, Player learner, Object teacher) {
        SpellLearnEvent event = new SpellLearnEvent(spell, learner, SpellLearnEvent.LearnSource.TEACH, teacher);
        EventUtil.call(event);
        return event.isCancelled();
    }
}

