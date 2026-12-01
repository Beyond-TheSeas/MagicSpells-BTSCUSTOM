/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.player.PlayerMoveEvent
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;

public class LightwalkSpell
extends BuffSpell {
    private final Map<UUID, Block> lightwalkers;
    private final Set<Material> allowedTypes;
    private Material material;

    public LightwalkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String materialName = this.getConfigString("material", "GLOWSTONE");
        this.material = Util.getMaterial(materialName);
        if (this.material == null) {
            MagicSpells.error("LightwalkSpell " + this.internalName + " has an invalid material defined");
            this.material = Material.GLOWSTONE;
        }
        this.lightwalkers = new HashMap<UUID, Block>();
        this.allowedTypes = new HashSet<Material>();
        List<String> blockList = this.getConfigStringList("allowed-types", null);
        if (blockList != null) {
            for (String str : blockList) {
                Material material = Util.getMaterial(str);
                if (material == null) {
                    MagicSpells.error("LightwalkSpell " + this.internalName + " has an invalid block defined " + str);
                    continue;
                }
                this.allowedTypes.add(material);
            }
        } else {
            this.allowedTypes.add(Material.GRASS);
            this.allowedTypes.add(Material.DIRT);
            this.allowedTypes.add(Material.GRAVEL);
            this.allowedTypes.add(Material.STONE);
            this.allowedTypes.add(Material.NETHERRACK);
            this.allowedTypes.add(Material.SOUL_SAND);
            this.allowedTypes.add(Material.SAND);
            this.allowedTypes.add(Material.SANDSTONE);
            this.allowedTypes.add(Material.GLASS);
            this.allowedTypes.add(Material.WOOL);
            this.allowedTypes.add(Material.BRICK);
            this.allowedTypes.add(Material.OBSIDIAN);
            this.allowedTypes.add(Material.WOOD);
            this.allowedTypes.add(Material.LOG);
            this.allowedTypes.add(Material.LOG_2);
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.lightwalkers.put(entity.getUniqueId(), entity.getLocation().getBlock().getRelative(BlockFace.DOWN));
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.lightwalkers.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        Block b = this.lightwalkers.remove(entity.getUniqueId());
        if (b == null) {
            return;
        }
        if (!(entity instanceof Player)) {
            return;
        }
        ((Player)entity).sendBlockChange(b.getLocation(), b.getType(), b.getData());
    }

    @Override
    protected void turnOff() {
        for (UUID id : this.lightwalkers.keySet()) {
            Block b;
            Entity entity = Bukkit.getEntity((UUID)id);
            if (!(entity instanceof Player) || (b = this.lightwalkers.get(id)) == null) continue;
            ((Player)entity).sendBlockChange(b.getLocation(), b.getType(), b.getData());
        }
        this.lightwalkers.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player player = event.getPlayer();
        if (!this.isActive((LivingEntity)player)) {
            return;
        }
        Block oldBlock = this.lightwalkers.get(player.getUniqueId());
        Block newBlock = player.getLocation().getBlock().getRelative(BlockFace.DOWN);
        if (oldBlock == null) {
            return;
        }
        if (newBlock == null) {
            return;
        }
        if (oldBlock.equals(newBlock)) {
            return;
        }
        if (!this.allowedTypes.contains(newBlock.getType())) {
            return;
        }
        if (BlockUtils.isAir(newBlock.getType())) {
            return;
        }
        if (this.isExpired((LivingEntity)player)) {
            this.turnOff((LivingEntity)player);
            return;
        }
        this.addUseAndChargeCost((LivingEntity)player);
        this.lightwalkers.put(player.getUniqueId(), newBlock);
        player.sendBlockChange(newBlock.getLocation(), this.material, (byte)0);
        if (oldBlock != null) {
            player.sendBlockChange(oldBlock.getLocation(), oldBlock.getType(), oldBlock.getData());
        }
    }
}

