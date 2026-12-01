/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.event.player.PlayerToggleSneakEvent
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockPlatform;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class CarpetSpell
extends BuffSpell {
    private final Map<UUID, BlockPlatform> carpets;
    private final Set<UUID> falling;
    private Material platformMaterial;
    private final String materialName = this.getConfigString("platform-block", "GLASS");
    private final int platformSize;

    public CarpetSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.platformMaterial = Util.getMaterial(this.materialName);
        if (this.platformMaterial == null || !this.platformMaterial.isBlock()) {
            this.platformMaterial = null;
            MagicSpells.error("CarpetSpell " + this.internalName + " has an invalid platform-block defined! '" + this.materialName + "'");
        }
        this.platformSize = this.getConfigInt("size", 2);
        this.carpets = new HashMap<UUID, BlockPlatform>();
        this.falling = new HashSet<UUID>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.carpets.put(entity.getUniqueId(), new BlockPlatform(this.platformMaterial, Material.AIR, entity.getLocation().getBlock().getRelative(0, -1, 0), this.platformSize, true, "square"));
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.carpets.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        BlockPlatform platform = this.carpets.get(entity.getUniqueId());
        if (platform == null) {
            return;
        }
        platform.destroyPlatform();
        this.carpets.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        Util.forEachValueOrdered(this.carpets, BlockPlatform::destroyPlatform);
        this.carpets.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        boolean moved;
        Player player = event.getPlayer();
        BlockPlatform platform = this.carpets.get(player.getUniqueId());
        if (platform == null) {
            return;
        }
        if (this.isExpired((LivingEntity)player)) {
            this.turnOff((LivingEntity)player);
            return;
        }
        Block block = event.getTo().getBlock().getRelative(BlockFace.DOWN);
        if (this.falling.contains(player.getUniqueId())) {
            block = event.getTo().getBlock().getRelative(BlockFace.DOWN, 2);
        }
        if (moved = platform.isMoved(block, true)) {
            platform.movePlatform(block, true);
            this.addUseAndChargeCost((LivingEntity)player);
        }
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        if (!this.isActive((LivingEntity)player)) {
            return;
        }
        if (player.isSneaking()) {
            this.falling.remove(player.getUniqueId());
            return;
        }
        if (this.isExpired((LivingEntity)player)) {
            this.turnOff((LivingEntity)player);
            return;
        }
        Block block = player.getLocation().getBlock().getRelative(BlockFace.DOWN, 2);
        boolean moved = this.carpets.get(player.getUniqueId()).movePlatform(block);
        if (moved) {
            this.falling.add(player.getUniqueId());
            this.addUseAndChargeCost((LivingEntity)player);
        }
    }

    @EventHandler(priority=EventPriority.NORMAL, ignoreCancelled=true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (this.carpets.isEmpty()) {
            return;
        }
        Block block = event.getBlock();
        if (block.getType() != this.platformMaterial) {
            return;
        }
        if (Util.containsValueParallel(this.carpets, platform -> platform.blockInPlatform(block))) {
            event.setCancelled(true);
        }
    }
}

