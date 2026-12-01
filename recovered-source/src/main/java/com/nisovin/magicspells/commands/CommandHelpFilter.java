/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 */
package com.nisovin.magicspells.commands;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.commands.HelpPermission;
import com.nisovin.magicspells.shaded.acf.CommandHelp;
import com.nisovin.magicspells.shaded.acf.HelpEntry;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import com.nisovin.magicspells.shaded.acf.RootCommand;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import org.bukkit.command.CommandSender;

public class CommandHelpFilter {
    private static final Map<String, String> magicPerms = new HashMap<String, String>();

    public static void mapPerms() {
        for (RootCommand rootCommand : MagicSpells.getCommandManager().getRegisteredRootCommands()) {
            for (RegisteredCommand command : rootCommand.getSubCommands().values()) {
                HelpPermission annotation = command.getAnnotation(HelpPermission.class);
                if (annotation == null) continue;
                magicPerms.put(command.getCommand(), annotation.permission().getNode());
            }
        }
    }

    public static void filter(CommandSender sender, CommandHelp help) {
        HashSet<HelpEntry> toRemove = new HashSet<HelpEntry>();
        for (HelpEntry entry : help.getHelpEntries()) {
            String perm = magicPerms.get(entry.getCommand());
            if (perm == null || sender.hasPermission(perm)) continue;
            toRemove.add(entry);
        }
        for (HelpEntry entry : toRemove) {
            help.getHelpEntries().remove(entry);
        }
    }
}

