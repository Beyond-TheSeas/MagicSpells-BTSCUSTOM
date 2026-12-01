/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 */
package com.nisovin.magicspells.handlers;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.Util;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class LifeLengthTracker
implements Listener {
    private final Map<String, Long> lastSpawn = new HashMap<String, Long>();
    private final Map<String, Integer> lastLifeLength = new HashMap<String, Integer>();

    public LifeLengthTracker() {
        Util.forEachPlayerOnline(player -> this.lastSpawn.put(player.getName(), System.currentTimeMillis()));
        MagicSpells.registerEvents(this);
    }

    public int getCurrentLifeLength(Player player) {
        if (this.lastSpawn.containsKey(player.getName())) {
            long spawn = this.lastSpawn.get(player.getName());
            return (int)((System.currentTimeMillis() - spawn) / 1000L);
        }
        return 0;
    }

    public int getLastLifeLength(Player player) {
        if (this.lastLifeLength.containsKey(player.getName())) {
            return this.lastLifeLength.get(player.getName());
        }
        return 0;
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        this.lastSpawn.put(event.getPlayer().getName(), System.currentTimeMillis());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Long spawn = this.lastSpawn.remove(event.getPlayer().getName());
        if (spawn != null) {
            this.lastLifeLength.put(event.getPlayer().getName(), (int)((System.currentTimeMillis() - spawn) / 1000L));
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Long spawn = this.lastSpawn.remove(event.getEntity().getName());
        if (spawn != null) {
            this.lastLifeLength.put(event.getEntity().getName(), (int)((System.currentTimeMillis() - spawn) / 1000L));
        }
    }

    @EventHandler
    public void onRespawn(PlayerRespawnEvent event) {
        this.lastSpawn.put(event.getPlayer().getName(), System.currentTimeMillis());
    }
}

