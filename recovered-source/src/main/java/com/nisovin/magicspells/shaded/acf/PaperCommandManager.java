/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.BukkitCommandCompletionContext;
import com.nisovin.magicspells.shaded.acf.BukkitCommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.BukkitCommandManager;
import com.nisovin.magicspells.shaded.acf.CommandCompletions;
import com.nisovin.magicspells.shaded.acf.CommandContexts;
import com.nisovin.magicspells.shaded.acf.PaperAsyncTabCompleteHandler;
import com.nisovin.magicspells.shaded.acf.PaperBrigadierManager;
import com.nisovin.magicspells.shaded.acf.PaperCommandCompletions;
import com.nisovin.magicspells.shaded.acf.PaperCommandContexts;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;

public class PaperCommandManager
extends BukkitCommandManager {
    private boolean brigadierAvailable;

    public PaperCommandManager(Plugin plugin) {
        super(plugin);
        try {
            Class.forName("com.destroystokyo.paper.event.server.AsyncTabCompleteEvent");
            plugin.getServer().getPluginManager().registerEvents((Listener)new PaperAsyncTabCompleteHandler(this), plugin);
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
        try {
            Class.forName("com.destroystokyo.paper.event.brigadier.CommandRegisteredEvent");
            this.brigadierAvailable = true;
        }
        catch (ClassNotFoundException classNotFoundException) {
            // empty catch block
        }
    }

    @Override
    public void enableUnstableAPI(String api) {
        super.enableUnstableAPI(api);
        if ("brigadier".equals(api) && this.brigadierAvailable) {
            new PaperBrigadierManager(this.plugin, this);
        }
    }

    @Override
    public synchronized CommandContexts<BukkitCommandExecutionContext> getCommandContexts() {
        if (this.contexts == null) {
            this.contexts = new PaperCommandContexts(this);
        }
        return this.contexts;
    }

    @Override
    public synchronized CommandCompletions<BukkitCommandCompletionContext> getCommandCompletions() {
        if (this.completions == null) {
            this.completions = new PaperCommandCompletions(this);
        }
        return this.completions;
    }
}

