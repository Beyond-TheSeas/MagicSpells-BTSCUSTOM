/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  net.milkbowl.vault.economy.Economy
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.RegisteredServiceProvider
 */
package com.nisovin.magicspells.handlers;

import com.nisovin.magicspells.util.compat.CompatBasics;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.plugin.RegisteredServiceProvider;

public class MoneyHandler {
    private Economy economy;

    public MoneyHandler() {
        RegisteredServiceProvider<Economy> provider = CompatBasics.getServiceProvider(Economy.class);
        if (provider != null) {
            this.economy = (Economy)provider.getProvider();
        }
    }

    public boolean hasMoney(Player player, float money) {
        if (this.economy == null) {
            return false;
        }
        return this.economy.has((OfflinePlayer)player, (double)money);
    }

    public void removeMoney(Player player, float money) {
        if (this.economy == null) {
            return;
        }
        this.economy.withdrawPlayer((OfflinePlayer)player, (double)money);
    }

    public void addMoney(Player player, float money) {
        if (this.economy == null) {
            return;
        }
        this.economy.depositPlayer((OfflinePlayer)player, (double)money);
    }

    public double checkMoney(Player player) {
        if (this.economy == null) {
            return 0.0;
        }
        return this.economy.getBalance((OfflinePlayer)player);
    }
}

