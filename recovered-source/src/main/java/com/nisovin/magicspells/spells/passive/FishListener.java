/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerFishEvent
 *  org.bukkit.event.player.PlayerFishEvent$State
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.Util;
import java.util.EnumSet;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerFishEvent;

public class FishListener
extends PassiveListener {
    private final EnumSet<EntityType> types = EnumSet.noneOf(EntityType.class);
    private final EnumSet<PlayerFishEvent.State> states = EnumSet.noneOf(PlayerFishEvent.State.class);

    @Override
    public void initialize(String var) {
        String[] split;
        if (var == null || var.isEmpty()) {
            return;
        }
        block14: for (String s : split = var.replace(" ", "").toUpperCase().split(",")) {
            switch (s.toLowerCase()) {
                case "in_ground": 
                case "ground": {
                    this.states.add(PlayerFishEvent.State.IN_GROUND);
                    continue block14;
                }
                case "caught_fish": 
                case "fish": {
                    this.states.add(PlayerFishEvent.State.CAUGHT_FISH);
                    continue block14;
                }
                case "failed_attempt": 
                case "failed": 
                case "fail": {
                    this.states.add(PlayerFishEvent.State.FAILED_ATTEMPT);
                    continue block14;
                }
                default: {
                    EntityType type = Util.getEntityType(s);
                    if (type == null) {
                        return;
                    }
                    this.types.add(type);
                }
            }
        }
    }

    @EventHandler
    @OverridePriority
    public void onFish(PlayerFishEvent event) {
        PlayerFishEvent.State state = event.getState();
        Player player = event.getPlayer();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        Entity entity = event.getCaught();
        if (this.states.isEmpty()) {
            if (!this.isCancelStateOk(event.isCancelled())) {
                return;
            }
            boolean casted = this.passiveSpell.activate((LivingEntity)player, entity instanceof LivingEntity ? (LivingEntity)entity : null);
            if (!this.cancelDefaultAction(casted)) {
                return;
            }
            event.setCancelled(true);
            return;
        }
        if (!this.states.contains(state) && this.types.isEmpty()) {
            return;
        }
        switch (state) {
            case IN_GROUND: 
            case CAUGHT_FISH: 
            case FAILED_ATTEMPT: {
                if (!this.states.contains(state)) {
                    return;
                }
                if (!this.isCancelStateOk(event.isCancelled())) {
                    return;
                }
                boolean casted = this.passiveSpell.activate((LivingEntity)player, event.getHook().getLocation());
                if (!this.cancelDefaultAction(casted)) {
                    return;
                }
                event.setCancelled(true);
                break;
            }
            case CAUGHT_ENTITY: {
                if (entity == null) {
                    return;
                }
                if (!this.types.contains(entity.getType())) {
                    return;
                }
                if (!this.isCancelStateOk(event.isCancelled())) {
                    return;
                }
                boolean casted = this.passiveSpell.activate((LivingEntity)player, entity instanceof LivingEntity ? (LivingEntity)entity : null);
                if (!this.cancelDefaultAction(casted)) {
                    return;
                }
                event.setCancelled(true);
            }
        }
    }
}

