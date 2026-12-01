/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Chunk
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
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
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Chunk;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerMoveEvent;

public class StonevisionSpell
extends BuffSpell {
    private final Map<UUID, TransparentBlockSet> seers;
    private final Set<Material> transparentTypes;
    private int radius = this.getConfigInt("radius", 4);
    private final boolean unobfuscate = this.getConfigBoolean("unobfuscate", false);
    private Material material;

    public StonevisionSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> types;
        this.transparentTypes = new HashSet<Material>();
        String replaceMaterialName = this.getConfigString("material", "BARRIER");
        this.material = Util.getMaterial(replaceMaterialName);
        if (this.material == null || !this.material.isBlock()) {
            MagicSpells.error("StonevisionSpell '" + this.internalName + "' has an invalid material defined!");
            this.material = null;
        }
        if ((types = this.getConfigStringList("transparent-types", null)) != null) {
            for (String str : types) {
                Material material = Util.getMaterial(str);
                if (material == null || !material.isBlock()) continue;
                this.transparentTypes.add(material);
            }
        }
        if (this.transparentTypes.isEmpty()) {
            MagicSpells.error("StonevisionSpell '" + this.internalName + "' does not define any transparent types");
        }
        if (this.radius > MagicSpells.getGlobalRadius()) {
            this.radius = MagicSpells.getGlobalRadius();
        }
        this.seers = new HashMap<UUID, TransparentBlockSet>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        if (!(entity instanceof Player)) {
            return true;
        }
        this.seers.put(entity.getUniqueId(), new TransparentBlockSet((Player)entity, this.radius, this.transparentTypes));
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.seers.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        TransparentBlockSet t = this.seers.remove(entity.getUniqueId());
        if (t != null) {
            t.removeTransparency();
        }
    }

    @Override
    protected void turnOff() {
        for (TransparentBlockSet tbs : this.seers.values()) {
            tbs.removeTransparency();
        }
        this.seers.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerMove(PlayerMoveEvent event) {
        Player pl = event.getPlayer();
        if (!this.isActive((LivingEntity)pl)) {
            return;
        }
        if (this.isExpired((LivingEntity)pl)) {
            this.turnOff((LivingEntity)pl);
            return;
        }
        boolean moved = this.seers.get(pl.getUniqueId()).moveTransparency();
        if (!moved) {
            return;
        }
        this.addUseAndChargeCost((LivingEntity)pl);
    }

    private class TransparentBlockSet {
        private Player player;
        private Block center;
        private final int radius;
        private final Set<Material> types;
        private List<Block> blocks;
        private Set<Chunk> chunks;

        private TransparentBlockSet(Player player, int radius, Set<Material> types) {
            this.player = player;
            this.radius = radius;
            this.types = types;
            this.center = player.getLocation().getBlock();
            this.blocks = new ArrayList<Block>();
            if (StonevisionSpell.this.unobfuscate) {
                this.chunks = new HashSet<Chunk>();
            }
            this.setTransparency();
        }

        private void setTransparency() {
            ArrayList<Block> newBlocks = new ArrayList<Block>();
            int px = this.center.getX();
            int py = this.center.getY();
            int pz = this.center.getZ();
            if (!StonevisionSpell.this.unobfuscate) {
                for (int x = px - this.radius; x <= px + this.radius; ++x) {
                    for (int y = py - this.radius; y <= py + this.radius; ++y) {
                        for (int z = pz - this.radius; z <= pz + this.radius; ++z) {
                            Block block = this.center.getWorld().getBlockAt(x, y, z);
                            if (!this.types.contains(block.getType())) continue;
                            this.player.sendBlockChange(block.getLocation(), StonevisionSpell.this.material, (byte)0);
                            newBlocks.add(block);
                        }
                    }
                }
            } else {
                for (int x = px - this.radius - 1; x <= px + this.radius + 1; ++x) {
                    for (int y = py - this.radius - 1; y <= py + this.radius + 1; ++y) {
                        for (int z = pz - this.radius - 1; z <= pz + this.radius + 1; ++z) {
                            int dx = Math.abs(x - px);
                            int dy = Math.abs(y - py);
                            int dz = Math.abs(z - pz);
                            Block block = this.center.getWorld().getBlockAt(x, y, z);
                            if (this.types.contains(block.getType()) && dx <= this.radius && dy <= this.radius && dz <= this.radius) {
                                this.player.sendBlockChange(block.getLocation(), StonevisionSpell.this.material, (byte)0);
                                newBlocks.add(block);
                            } else if (!BlockUtils.isAir(block.getType())) {
                                this.player.sendBlockChange(block.getLocation(), block.getType(), block.getData());
                            }
                            Chunk c = block.getChunk();
                            this.chunks.add(c);
                        }
                    }
                }
            }
            this.blocks.stream().filter(b -> !newBlocks.contains(b)).forEachOrdered(b -> this.player.sendBlockChange(b.getLocation(), b.getType(), b.getData()));
            this.blocks = newBlocks;
        }

        private boolean moveTransparency() {
            if (this.player.isDead()) {
                this.player = PlayerNameUtils.getPlayer(this.player.getName());
            }
            Location loc = this.player.getLocation();
            if (!this.center.getWorld().equals(loc.getWorld()) || this.center.getX() != loc.getBlockX() || this.center.getY() != loc.getBlockY() || this.center.getZ() != loc.getBlockZ()) {
                this.center = loc.getBlock();
                this.setTransparency();
                return true;
            }
            return false;
        }

        private void removeTransparency() {
            Util.forEachOrdered(this.blocks, b -> this.player.sendBlockChange(b.getLocation(), b.getType(), b.getData()));
            this.blocks = null;
        }
    }
}

