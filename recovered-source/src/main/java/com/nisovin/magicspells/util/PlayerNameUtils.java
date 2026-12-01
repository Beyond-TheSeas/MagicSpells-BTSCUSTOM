/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public class PlayerNameUtils {
    public static Player getPlayerExact(String playerName) {
        return Bukkit.getPlayerExact((String)playerName);
    }

    public static Player getPlayer(String playername) {
        return Bukkit.getPlayer((String)playername);
    }

    public static OfflinePlayer getOfflinePlayer(String name) {
        return Bukkit.getOfflinePlayer((String)name);
    }
}

