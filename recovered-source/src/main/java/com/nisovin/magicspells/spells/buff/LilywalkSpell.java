/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerMoveEvent;

public class LilywalkSpell
extends BuffSpell {
    private final Map<UUID, Lilies> lilywalkers = new HashMap<UUID, Lilies>();

    public LilywalkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        Lilies lilies = new Lilies();
        lilies.move(entity.getLocation().getBlock());
        this.lilywalkers.put(entity.getUniqueId(), lilies);
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.lilywalkers.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        Lilies lilies = this.lilywalkers.remove(entity.getUniqueId());
        if (lilies == null) {
            return;
        }
        lilies.remove();
    }

    @Override
    protected void turnOff() {
        Util.forEachValueOrdered(this.lilywalkers, rec$ -> ((Lilies)rec$).remove());
        this.lilywalkers.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        Lilies lilies = this.lilywalkers.get(player.getUniqueId());
        if (lilies == null) {
            return;
        }
        if (this.isExpired((LivingEntity)player)) {
            this.turnOff((LivingEntity)player);
            return;
        }
        Block block = event.getTo().getBlock();
        boolean moved = lilies.isMoved(block);
        if (!moved) {
            return;
        }
        lilies.move(block);
        this.addUse((LivingEntity)player);
        this.chargeUseCost((LivingEntity)player);
    }

    @EventHandler(priority=EventPriority.NORMAL, ignoreCancelled=true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (this.lilywalkers.isEmpty()) {
            return;
        }
        Block block = event.getBlock();
        if (block.getType() != Material.WATER_LILY) {
            return;
        }
        if (Util.containsValueParallel(this.lilywalkers, lilies -> ((Lilies)lilies).contains(block))) {
            event.setCancelled(true);
        }
    }

    private static class Lilies {
        private Block center = null;
        private final Set<Block> blocks = new HashSet<Block>();

        private Lilies() {
        }

        private void move(Block center) {
            this.center = center;
            Iterator<Block> iter = this.blocks.iterator();
            while (iter.hasNext()) {
                Block b = iter.next();
                if (b.equals(center)) continue;
                b.setType(Material.AIR);
                iter.remove();
            }
            this.setToLily(center);
            this.setToLily(center.getRelative(BlockFace.NORTH));
            this.setToLily(center.getRelative(BlockFace.SOUTH));
            this.setToLily(center.getRelative(BlockFace.EAST));
            this.setToLily(center.getRelative(BlockFace.WEST));
            this.setToLily(center.getRelative(BlockFace.NORTH_WEST));
            this.setToLily(center.getRelative(BlockFace.NORTH_EAST));
            this.setToLily(center.getRelative(BlockFace.SOUTH_WEST));
            this.setToLily(center.getRelative(BlockFace.SOUTH_EAST));
        }

        private void setToLily(Block block) {
            if (!BlockUtils.isAir(block.getType())) {
                return;
            }
            BlockState state = block.getRelative(BlockFace.DOWN).getState();
            if ((state.getType() == Material.WATER || state.getType() == Material.STATIONARY_WATER) && BlockUtils.getWaterLevel(state) == 0) {
                block.setType(Material.WATER_LILY);
                this.blocks.add(block);
            }
        }

        private boolean isMoved(Block center) {
            return !Objects.equals(this.center, center);
        }

        private boolean contains(Block block) {
            return this.blocks.contains(block);
        }

        private void remove() {
            Util.forEachOrdered(this.blocks, block -> block.setType(Material.AIR));
            this.blocks.clear();
        }
    }
}

