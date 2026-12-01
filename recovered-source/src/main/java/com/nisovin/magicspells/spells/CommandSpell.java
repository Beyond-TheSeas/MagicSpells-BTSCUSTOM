/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.List;
import org.bukkit.command.CommandSender;

public abstract class CommandSpell
extends Spell {
    public CommandSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public boolean canCastWithItem() {
        return false;
    }

    @Override
    public boolean canCastByCommand() {
        return false;
    }

    @Override
    public abstract boolean castFromConsole(CommandSender var1, String[] var2);

    @Override
    public abstract List<String> tabComplete(CommandSender var1, String var2);
}

