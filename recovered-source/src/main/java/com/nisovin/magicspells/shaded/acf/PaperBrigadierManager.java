/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource
 *  com.destroystokyo.paper.event.brigadier.CommandRegisteredEvent
 *  com.mojang.brigadier.Command
 *  com.mojang.brigadier.suggestion.SuggestionProvider
 *  com.mojang.brigadier.tree.LiteralCommandNode
 *  org.bukkit.Bukkit
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.shaded.acf;

import com.destroystokyo.paper.brigadier.BukkitBrigadierCommandSource;
import com.destroystokyo.paper.event.brigadier.CommandRegisteredEvent;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.mojang.brigadier.tree.LiteralCommandNode;
import com.nisovin.magicspells.shaded.acf.ACFBrigadierManager;
import com.nisovin.magicspells.shaded.acf.LogLevel;
import com.nisovin.magicspells.shaded.acf.PaperCommandManager;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import com.nisovin.magicspells.shaded.acf.RootCommand;
import com.nisovin.magicspells.shaded.acf.UnstableAPI;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

@Deprecated
@UnstableAPI
public class PaperBrigadierManager
implements Listener {
    private final PaperCommandManager manager;
    private final ACFBrigadierManager<BukkitBrigadierCommandSource> brigadierManager;

    public PaperBrigadierManager(Plugin plugin, PaperCommandManager manager) {
        manager.verifyUnstableAPI("brigadier");
        manager.log(LogLevel.INFO, "Enabled Brigadier Support!");
        this.manager = manager;
        this.brigadierManager = new ACFBrigadierManager(manager);
        Bukkit.getPluginManager().registerEvents((Listener)this, plugin);
    }

    @EventHandler
    public void onCommandRegister(CommandRegisteredEvent<BukkitBrigadierCommandSource> event) {
        RootCommand acfCommand = this.manager.getRootCommand(event.getCommandLabel());
        if (acfCommand != null) {
            event.setLiteral(this.brigadierManager.register(acfCommand, (LiteralCommandNode<BukkitBrigadierCommandSource>)event.getLiteral(), (SuggestionProvider<BukkitBrigadierCommandSource>)event.getBrigadierCommand(), (Command<BukkitBrigadierCommandSource>)event.getBrigadierCommand(), this::checkPermRoot, this::checkPermSub));
        }
    }

    private boolean checkPermSub(RegisteredCommand registeredCommand, BukkitBrigadierCommandSource sender) {
        return registeredCommand.hasPermission(this.manager.getCommandIssuer(sender.getBukkitSender()));
    }

    private boolean checkPermRoot(RootCommand rootCommand, BukkitBrigadierCommandSource sender) {
        return rootCommand.hasAnyPermission(this.manager.getCommandIssuer(sender.getBukkitSender()));
    }
}

