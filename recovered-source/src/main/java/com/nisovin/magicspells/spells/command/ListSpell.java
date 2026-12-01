/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.ConsoleCommandSender
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.spells.PassiveSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.SpellFilter;
import java.util.Collection;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class ListSpell
extends CommandSpell {
    private final List<String> spellsToHide = this.getConfigStringList("spells-to-hide", null);
    private final int lineLength = 60;
    private final boolean reloadGrantedSpells = this.getConfigBoolean("reload-granted-spells", true);
    private final boolean onlyShowCastableSpells = this.getConfigBoolean("only-show-castable-spells", false);
    private final String strPrefix = this.getConfigString("str-prefix", "Known spells:");
    private final String strNoSpells = this.getConfigString("str-no-spells", "You do not know any spells.");
    private final SpellFilter spellFilter;

    public ListSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.spellFilter = SpellFilter.fromConfig(config, "spells." + this.internalName + ".filter");
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            int i;
            Player p;
            Player player = (Player)livingEntity;
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            String extra = "";
            if (args2 != null && args2.length > 0 && spellbook.hasAdvancedPerm("list") && (p = PlayerNameUtils.getPlayer(args2[0])) != null) {
                spellbook = MagicSpells.getSpellbook(p);
                extra = '(' + p.getDisplayName() + ") ";
            }
            if (spellbook != null && this.reloadGrantedSpells) {
                spellbook.addGrantedSpells();
            }
            if (spellbook == null || spellbook.getSpells().isEmpty()) {
                this.sendMessage(this.strNoSpells, (LivingEntity)player, args2);
                return Spell.PostCastAction.HANDLE_NORMALLY;
            }
            String s = "";
            for (Spell spell : spellbook.getSpells()) {
                if (!this.shouldListSpell(spell, spellbook)) continue;
                if (s.isEmpty()) {
                    s = spell.getName();
                    continue;
                }
                s = s + ", " + spell.getName();
            }
            s = this.strPrefix + ' ' + extra + s;
            while (s.length() > 60 && (i = s.substring(0, 60).lastIndexOf(32)) >= 0) {
                this.sendMessage(s.substring(0, i), (LivingEntity)player, args2);
                s = s.substring(i + 1);
            }
            if (!s.isEmpty()) {
                this.sendMessage(s, (LivingEntity)player, args2);
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        StringBuilder s = new StringBuilder();
        Collection<Spell> spells = MagicSpells.spells();
        if (args2 != null && args2.length > 0) {
            Player p = PlayerNameUtils.getPlayer(args2[0]);
            if (p == null) {
                sender.sendMessage("No such player.");
                return true;
            }
            spells = MagicSpells.getSpellbook(p).getSpells();
            s.append(p.getName()).append("'s spells: ");
        } else {
            s.append("All spells: ");
        }
        for (Spell spell : spells) {
            s.append(spell.getName());
            s.append(' ');
        }
        sender.sendMessage(s.toString());
        return true;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        if (sender instanceof ConsoleCommandSender && !partial.contains(" ")) {
            return this.tabCompletePlayerName(sender, partial);
        }
        return null;
    }

    private boolean shouldListSpell(Spell spell, Spellbook spellbook) {
        if (spell.isHelperSpell()) {
            return false;
        }
        if (this.onlyShowCastableSpells && (!spellbook.canCast(spell) || spell instanceof PassiveSpell)) {
            return false;
        }
        if (this.spellsToHide != null && this.spellsToHide.contains(spell.getInternalName())) {
            return false;
        }
        return this.spellFilter.check(spell);
    }
}

