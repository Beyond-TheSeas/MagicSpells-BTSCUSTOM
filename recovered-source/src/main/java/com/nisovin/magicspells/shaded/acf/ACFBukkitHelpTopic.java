/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandSender
 *  org.bukkit.help.GenericCommandHelpTopic
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.ACFUtil;
import com.nisovin.magicspells.shaded.acf.BukkitCommandIssuer;
import com.nisovin.magicspells.shaded.acf.BukkitCommandManager;
import com.nisovin.magicspells.shaded.acf.BukkitRootCommand;
import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import java.util.ArrayList;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.help.GenericCommandHelpTopic;

public class ACFBukkitHelpTopic
extends GenericCommandHelpTopic {
    public ACFBukkitHelpTopic(BukkitCommandManager manager, BukkitRootCommand command) {
        super((Command)command);
        final ArrayList<String> messages = new ArrayList<String>();
        BukkitCommandIssuer captureIssuer = new BukkitCommandIssuer(manager, (CommandSender)Bukkit.getConsoleSender()){

            @Override
            public void sendMessageInternal(String message) {
                messages.add(message);
            }
        };
        manager.generateCommandHelp((CommandIssuer)captureIssuer, command).showHelp(captureIssuer);
        this.fullText = ACFUtil.join(messages, "\n");
    }
}

