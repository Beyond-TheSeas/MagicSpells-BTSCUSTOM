/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.comphenix.protocol.PacketType
 *  com.comphenix.protocol.PacketType$Play$Server
 *  com.comphenix.protocol.ProtocolLibrary
 *  com.comphenix.protocol.ProtocolManager
 *  com.comphenix.protocol.events.PacketAdapter
 *  com.comphenix.protocol.events.PacketEvent
 *  com.comphenix.protocol.events.PacketListener
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.util;

import com.comphenix.protocol.PacketType;
import com.comphenix.protocol.ProtocolLibrary;
import com.comphenix.protocol.ProtocolManager;
import com.comphenix.protocol.events.PacketAdapter;
import com.comphenix.protocol.events.PacketEvent;
import com.nisovin.magicspells.MagicSpells;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class MessageBlocker {
    private final Set<String> blocking = Collections.synchronizedSet(new HashSet());
    private PacketListener packetListener;

    public MessageBlocker() {
        ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();
        this.packetListener = new PacketListener();
        protocolManager.addPacketListener((com.comphenix.protocol.events.PacketListener)this.packetListener);
    }

    public void addPlayer(Player player) {
        this.blocking.add(player.getName());
    }

    public void removePlayer(Player player) {
        this.blocking.remove(player.getName());
    }

    public void turnOff() {
        if (this.packetListener == null) {
            return;
        }
        ProtocolManager protocolManager = ProtocolLibrary.getProtocolManager();
        protocolManager.removePacketListener((com.comphenix.protocol.events.PacketListener)this.packetListener);
        this.packetListener = null;
    }

    private class PacketListener
    extends PacketAdapter {
        PacketListener() {
            super((Plugin)MagicSpells.plugin, new PacketType[]{PacketType.Play.Server.CHAT});
        }

        public void onPacketSending(PacketEvent event) {
            if (!MessageBlocker.this.blocking.contains(event.getPlayer().getName())) {
                return;
            }
            event.setCancelled(true);
        }
    }
}

