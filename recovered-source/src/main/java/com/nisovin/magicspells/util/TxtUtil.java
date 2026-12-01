/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TxtUtil {
    public static String getStringNumber(double number, int places) {
        if (places < 0) {
            return number + "";
        }
        if (places == 0) {
            return (int)Math.round(number) + "";
        }
        int x = (int)Math.pow(10.0, places);
        return (double)Math.round(number * (double)x) / (double)x + "";
    }

    public static String getStringNumber(String textNumber, int places) {
        String ret;
        try {
            ret = TxtUtil.getStringNumber(Double.parseDouble(textNumber), places);
        }
        catch (NumberFormatException nfe) {
            ret = textNumber;
        }
        return ret;
    }

    public static String escapeJSON(String str) {
        return str.replaceAll("[\"\\\\]", "\\\\$0");
    }

    public static String escapeMatcher(String str) {
        return str.replaceAll("[$\\\\]", "\\\\$0");
    }

    public static List<String> tabCompleteSpellName(CommandSender sender, String partial) {
        ArrayList<String> matches = new ArrayList<String>();
        if (sender instanceof Player) {
            Spellbook spellbook = MagicSpells.getSpellbook((Player)sender);
            for (Spell spell : spellbook.getSpells()) {
                if (spellbook.canTeach(spell)) continue;
                if (spell.getName().toLowerCase().startsWith(partial)) {
                    matches.add(spell.getName());
                    continue;
                }
                String[] aliases = spell.getAliases();
                if (aliases == null) continue;
                for (String alias : aliases) {
                    if (!alias.toLowerCase().startsWith(partial)) continue;
                    matches.add(alias);
                }
            }
        } else if (sender.isOp()) {
            for (Spell spell : MagicSpells.spells()) {
                if (spell.getName().toLowerCase().startsWith(partial)) {
                    matches.add(spell.getName());
                    continue;
                }
                String[] aliases = spell.getAliases();
                if (aliases == null) continue;
                for (String alias : aliases) {
                    if (!alias.toLowerCase().startsWith(partial)) continue;
                    matches.add(alias);
                }
            }
        }
        if (!matches.isEmpty()) {
            return matches;
        }
        return null;
    }

    public static String getPossessiveName(String name) {
        name = name.trim();
        return name + "'" + (name.endsWith("s") ? "" : "s");
    }
}

