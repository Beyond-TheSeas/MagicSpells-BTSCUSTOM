/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.destroystokyo.paper.event.server.AsyncTabCompleteEvent
 *  org.bukkit.command.CommandSender
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 */
package com.nisovin.magicspells.shaded.acf;

import com.destroystokyo.paper.event.server.AsyncTabCompleteEvent;
import com.nisovin.magicspells.shaded.acf.ACFPatterns;
import com.nisovin.magicspells.shaded.acf.ACFUtil;
import com.nisovin.magicspells.shaded.acf.BukkitCommandIssuer;
import com.nisovin.magicspells.shaded.acf.CommandCompletions;
import com.nisovin.magicspells.shaded.acf.LogLevel;
import com.nisovin.magicspells.shaded.acf.PaperCommandManager;
import com.nisovin.magicspells.shaded.acf.RootCommand;
import java.util.Arrays;
import java.util.List;
import org.bukkit.command.CommandSender;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

class PaperAsyncTabCompleteHandler
implements Listener {
    private final PaperCommandManager manager;

    PaperAsyncTabCompleteHandler(PaperCommandManager manager) {
        this.manager = manager;
        manager.log(LogLevel.INFO, "Enabled Asynchronous Tab Completion Support!");
    }

    @EventHandler(ignoreCancelled=true)
    public void onAsyncTabComplete(AsyncTabCompleteEvent event) {
        block5: {
            String buffer = event.getBuffer();
            if (!event.isCommand() && !buffer.startsWith("/") || buffer.indexOf(32) == -1) {
                return;
            }
            try {
                List<String> completions = this.getCompletions(buffer, event.getCompletions(), event.getSender(), true);
                if (completions != null) {
                    if (completions.size() == 1 && completions.get(0).equals("")) {
                        completions.set(0, " ");
                    }
                    event.setCompletions(completions);
                    event.setHandled(true);
                }
            }
            catch (Exception e) {
                if (e instanceof CommandCompletions.SyncCompletionRequired) break block5;
                throw e;
            }
        }
    }

    private List<String> getCompletions(String buffer, List<String> existingCompletions, CommandSender sender, boolean async) {
        String[] stringArray;
        String[] args2 = ACFPatterns.SPACE.split(buffer, -1);
        String commandLabel = PaperAsyncTabCompleteHandler.stripLeadingSlash(args2[0]);
        if (args2.length > 1) {
            stringArray = Arrays.copyOfRange(args2, 1, args2.length);
        } else {
            String[] stringArray2 = new String[1];
            stringArray = stringArray2;
            stringArray2[0] = "";
        }
        args2 = stringArray;
        RootCommand rootCommand = this.manager.getRootCommand(commandLabel);
        if (rootCommand == null) {
            return null;
        }
        BukkitCommandIssuer issuer = this.manager.getCommandIssuer(sender);
        List<String> completions = rootCommand.getTabCompletions(issuer, commandLabel, args2, false, async);
        return ACFUtil.preformOnImmutable(existingCompletions, list -> list.addAll(completions));
    }

    private static String stripLeadingSlash(String arg) {
        return arg.startsWith("/") ? arg.substring(1) : arg;
    }
}

