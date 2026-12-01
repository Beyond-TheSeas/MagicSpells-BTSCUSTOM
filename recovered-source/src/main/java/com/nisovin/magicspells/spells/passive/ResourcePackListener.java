/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerResourcePackStatusEvent
 *  org.bukkit.event.player.PlayerResourcePackStatusEvent$Status
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.EnumSet;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerResourcePackStatusEvent;

public class ResourcePackListener
extends PassiveListener {
    private final EnumSet<PlayerResourcePackStatusEvent.Status> packStatus = EnumSet.noneOf(PlayerResourcePackStatusEvent.Status.class);

    @Override
    public void initialize(String var) {
        if (var == null || var.isEmpty()) {
            return;
        }
        switch (var.toLowerCase()) {
            case "successfully_loaded": 
            case "loaded": {
                this.packStatus.add(PlayerResourcePackStatusEvent.Status.SUCCESSFULLY_LOADED);
                break;
            }
            case "declined": {
                this.packStatus.add(PlayerResourcePackStatusEvent.Status.DECLINED);
                break;
            }
            case "failed_download": 
            case "failed": {
                this.packStatus.add(PlayerResourcePackStatusEvent.Status.FAILED_DOWNLOAD);
                break;
            }
            case "accepted": {
                this.packStatus.add(PlayerResourcePackStatusEvent.Status.ACCEPTED);
            }
        }
    }

    @EventHandler
    @OverridePriority
    public void onPlayerResourcePack(PlayerResourcePackStatusEvent event) {
        if (!this.hasSpell((LivingEntity)event.getPlayer())) {
            return;
        }
        if (!this.packStatus.isEmpty() && !this.packStatus.contains(event.getStatus())) {
            return;
        }
        this.passiveSpell.activate((LivingEntity)event.getPlayer());
    }
}

