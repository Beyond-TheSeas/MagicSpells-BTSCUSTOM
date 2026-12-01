/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockPlatform;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class FrostwalkSpell
extends BuffSpell {
    private final Map<UUID, BlockPlatform> frostwalkers;
    private final int size = this.getConfigInt("size", 2);
    private final boolean leaveFrozen = this.getConfigBoolean("leave-frozen", false);

    public FrostwalkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.frostwalkers = new HashMap<UUID, BlockPlatform>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.frostwalkers.put(entity.getUniqueId(), new BlockPlatform(Material.ICE, Material.STATIONARY_WATER, entity.getLocation().getBlock().getRelative(0, -1, 0), this.size, !this.leaveFrozen, "square"));
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.frostwalkers.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        BlockPlatform platform = this.frostwalkers.get(entity.getUniqueId());
        if (platform == null) {
            return;
        }
        platform.destroyPlatform();
        this.frostwalkers.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        Util.forEachValueOrdered(this.frostwalkers, BlockPlatform::destroyPlatform);
        this.frostwalkers.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        Block block;
        Player player = event.getPlayer();
        if (!this.isActive((LivingEntity)player)) {
            return;
        }
        if (this.isExpired((LivingEntity)player)) {
            this.turnOff((LivingEntity)player);
            return;
        }
        boolean teleportUp = false;
        Location locationTo = event.getTo();
        Location locationFrom = event.getFrom();
        double locationToY = locationTo.getY();
        double locationFromY = locationFrom.getY();
        Block locationToBlock = locationTo.getBlock();
        if (locationToY > locationFromY && locationToY % 1.0 > 0.62 && (locationToBlock.getType() == Material.WATER || locationToBlock.getType() == Material.STATIONARY_WATER) && BlockUtils.isAir(locationToBlock.getRelative(0, 1, 0).getType())) {
            block = locationToBlock;
            teleportUp = true;
        } else {
            block = locationToBlock.getRelative(0, -1, 0);
        }
        boolean moved = this.frostwalkers.get(player.getUniqueId()).movePlatform(block);
        if (!moved) {
            return;
        }
        this.addUseAndChargeCost((LivingEntity)player);
        if (teleportUp) {
            Location loc = player.getLocation().clone();
            loc.setY((double)(locationTo.getBlockY() + 1));
            player.teleport(loc);
        }
    }

    @EventHandler(ignoreCancelled=true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (this.frostwalkers.isEmpty()) {
            return;
        }
        Block block = event.getBlock();
        if (block.getType() != Material.ICE) {
            return;
        }
        if (Util.containsValueParallel(this.frostwalkers, platform -> platform.blockInPlatform(block))) {
            event.setCancelled(true);
        }
    }
}

