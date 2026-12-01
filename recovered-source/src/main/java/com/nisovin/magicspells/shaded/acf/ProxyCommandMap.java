/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandException
 *  org.bukkit.command.CommandMap
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.SimpleCommandMap
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.ACFPatterns;
import com.nisovin.magicspells.shaded.acf.BukkitCommandManager;
import com.nisovin.magicspells.shaded.acf.RootCommand;
import java.util.List;
import java.util.Locale;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.SimpleCommandMap;

class ProxyCommandMap
extends SimpleCommandMap {
    private BukkitCommandManager manager;
    CommandMap proxied;

    ProxyCommandMap(BukkitCommandManager manager, CommandMap proxied) {
        super(Bukkit.getServer());
        this.manager = manager;
        this.proxied = proxied;
    }

    public void registerAll(String fallbackPrefix, List<Command> commands) {
        this.proxied.registerAll(fallbackPrefix, commands);
    }

    public boolean register(String label, String fallbackPrefix, Command command) {
        if (this.isOurCommand(command)) {
            return super.register(label, fallbackPrefix, command);
        }
        return this.proxied.register(label, fallbackPrefix, command);
    }

    boolean isOurCommand(String cmdLine) {
        String[] args2 = ACFPatterns.SPACE.split(cmdLine);
        return args2.length != 0 && this.isOurCommand((Command)this.knownCommands.get(args2[0].toLowerCase(Locale.ENGLISH)));
    }

    boolean isOurCommand(Command command) {
        return command instanceof RootCommand && ((RootCommand)command).getManager() == this.manager;
    }

    public boolean register(String fallbackPrefix, Command command) {
        if (this.isOurCommand(command)) {
            return super.register(fallbackPrefix, command);
        }
        return this.proxied.register(fallbackPrefix, command);
    }

    public boolean dispatch(CommandSender sender, String cmdLine) throws CommandException {
        if (this.isOurCommand(cmdLine)) {
            return super.dispatch(sender, cmdLine);
        }
        return this.proxied.dispatch(sender, cmdLine);
    }

    public void clearCommands() {
        super.clearCommands();
        this.proxied.clearCommands();
    }

    public Command getCommand(String name) {
        if (this.isOurCommand(name)) {
            return super.getCommand(name);
        }
        return this.proxied.getCommand(name);
    }

    public List<String> tabComplete(CommandSender sender, String cmdLine) throws IllegalArgumentException {
        if (this.isOurCommand(cmdLine)) {
            return super.tabComplete(sender, cmdLine);
        }
        return this.proxied.tabComplete(sender, cmdLine);
    }
}

