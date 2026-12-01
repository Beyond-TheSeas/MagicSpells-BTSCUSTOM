/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.command;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.spells.CommandSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class HelpSpell
extends CommandSpell {
    private final boolean requireKnownSpell = this.getConfigBoolean("require-known-spell", true);
    private final String strUsage = this.getConfigString("str-usage", "Usage: /cast " + this.name + " <spell>");
    private final String strNoSpell = this.getConfigString("str-no-spell", "You do not know a spell by that name.");
    private final String strDescLine = this.getConfigString("str-desc-line", "%s - %d");
    private final String strCostLine = this.getConfigString("str-cost-line", "Cost: %c");

    public HelpSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (args2 == null || args2.length == 0) {
                this.sendMessage(this.strUsage, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Spell spell = MagicSpells.getSpellByInGameName(Util.arrayJoin(args2, ' '));
            Spellbook spellbook = MagicSpells.getSpellbook(player);
            if (spell == null || this.requireKnownSpell && (spellbook == null || !spellbook.hasSpell(spell))) {
                this.sendMessage(this.strNoSpell, (LivingEntity)player, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            this.sendMessage(this.strDescLine, (LivingEntity)player, args2, "%s", spell.getName(), "%d", spell.getDescription());
            if (spell.getCostStr() != null && !spell.getCostStr().isEmpty()) {
                this.sendMessage(this.strCostLine, (LivingEntity)player, args2, "%c", spell.getCostStr());
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castFromConsole(CommandSender sender, String[] args2) {
        return false;
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        String[] args2 = Util.splitParams(partial);
        if (sender instanceof Player && args2.length == 1) {
            return this.tabCompleteSpellName(sender, partial);
        }
        return null;
    }
}

