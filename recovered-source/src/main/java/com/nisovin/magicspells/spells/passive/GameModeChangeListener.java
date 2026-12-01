/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.GameMode
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerGameModeChangeEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.EnumSet;
import org.bukkit.GameMode;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerGameModeChangeEvent;

public class GameModeChangeListener
extends PassiveListener {
    private final EnumSet<GameMode> gameModes = EnumSet.noneOf(GameMode.class);

    @Override
    public void initialize(String var) {
        if (var == null || var.isEmpty()) {
            return;
        }
        try {
            GameMode gameMode = GameMode.valueOf((String)var.toUpperCase());
            this.gameModes.add(gameMode);
        }
        catch (Exception exception) {
            // empty catch block
        }
    }

    @EventHandler
    @OverridePriority
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        Player player = event.getPlayer();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (this.gameModes.isEmpty()) {
            boolean casted = this.passiveSpell.activate((LivingEntity)player);
            if (this.cancelDefaultAction(casted)) {
                event.setCancelled(true);
            }
            return;
        }
        if (!this.gameModes.contains(event.getNewGameMode())) {
            return;
        }
        boolean casted = this.passiveSpell.activate((LivingEntity)player);
        if (this.cancelDefaultAction(casted)) {
            event.setCancelled(true);
        }
    }
}

