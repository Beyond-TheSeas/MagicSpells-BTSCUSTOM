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
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.CastItem;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class UnbindSpell
extends CommandSpell {
    private final List<String> allowedSpellsNames = this.getConfigStringList("allowed-spells", null);
    private Set<Spell> allowedSpells = null;
    private final String strUsage;
    private final String strNoSpell;
    private final String strNotBound;
    private final String strUnbindAll;
    private final String strCantUnbind;
    private final String strCantBindSpell;

    public UnbindSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.allowedSpellsNames != null && !this.allowedSpellsNames.isEmpty()) {
            this.allowedSpells = new HashSet<Spell>();
            for (String n : this.allowedSpellsNames) {
                Spell s = MagicSpells.getSpellByInternalName(n);
                if (s != null) {
                    this.allowedSpells.add(s);
                    continue;
                }
                MagicSpells.plugin.getLogger().warning("Invalid spell defined: " + n);
            }
        }
        this.strUsage = this.getConfigString("str-usage", "You must specify a spell name.");
        this.strNoSpell = this.getConfigString("str-no-spell", "You do not know a spell by that name.");
        this.strNotBound = this.getConfigString("str-not-bound", "That spell is not bound to that item.");
        this.strUnbindAll = this.getConfigString("str-unbind-all", "All spells from your item were cleared.");
        this.strCantUnbind = this.getConfigString("str-cant-unbind", "You cannot unbind this spell");
        this.strCantBindSpell = this.getConfigString("str-cant-bind-spell", "That spell cannot be bound to an item.");
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2 == null || args2.length == 0) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            CastItem item = new CastItem(player.getEquipment().getItemInMainHand());
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            if (args2[0] != null && args2[0].equalsIgnoreCase("*")) {
                ArrayList spells = new ArrayList();
                for (CastItem i : spellbook.getItemSpells().keySet()) {
                    if (!i.equals(item)) continue;
                    spells.addAll(spellbook.getItemSpells().get(i));
                }
                for (Spell s : spells) {
                    spellbook.removeCastItem(s, item);
                }
                spellbook.save();
                spellbook.reload();
                this.sendMessage(this.strUnbindAll, (LivingEntity)player, args2);
                this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
                return Spell.PostCastAction.NO_MESSAGES;
            }
            Spell spell = MagicSpells.getSpellByInGameName(Util.arrayJoin(args2, ' '));
            if (spell == null || spellbook == null) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!spellbook.hasSpell(spell)) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (!spell.canCastWithItem()) {
                this.sendMessage(this.strCantBindSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.allowedSpells != null && !this.allowedSpells.contains(spell)) {
                this.sendMessage(this.strCantUnbind, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            boolean removed = spellbook.removeCastItem(spell, item);
            if (!removed) {
                this.sendMessage(this.strNotBound, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            spellbook.save();
            this.sendMessage(this.strCastSelf, (LivingEntity)player, args2, "%s", spell.getName());
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        return false;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        if (sender instanceof Player && !partial.contains(" ")) {
            return this.tabCompleteSpellName(sender, partial);
        }
        return null;
    }
}

