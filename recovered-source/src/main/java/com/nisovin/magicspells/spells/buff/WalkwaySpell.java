/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.util.Vector;

public class WalkwaySpell
extends BuffSpell {
    private final Map<UUID, Platform> platforms;
    private Material material;
    private final int size;
    private WalkwayListener listener;

    public WalkwaySpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String materialName = this.getConfigString("platform-type", "WOOD");
        this.material = Util.getMaterial(materialName);
        if (this.material == null || !this.material.isBlock()) {
            MagicSpells.error("WalkwaySpell '" + this.internalName + "' has an invalid platform-type defined!");
            this.material = null;
        }
        this.size = this.getConfigInt("size", 6);
        this.platforms = new HashMap<UUID, Platform>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.platforms.put(entity.getUniqueId(), new Platform(entity, this.material, this.size));
        this.registerListener();
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.platforms.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        Platform platform = this.platforms.remove(entity.getUniqueId());
        if (platform == null) {
            return;
        }
        platform.remove();
        this.unregisterListener();
    }

    @Override
    protected void turnOff() {
        Util.forEachValueOrdered(this.platforms, Platform::remove);
        this.platforms.clear();
        this.unregisterListener();
    }

    private void registerListener() {
        if (this.listener != null) {
            return;
        }
        this.listener = new WalkwayListener();
        this.registerEvents(this.listener);
    }

    private void unregisterListener() {
        if (this.listener == null || !this.platforms.isEmpty()) {
            return;
        }
        this.unregisterEvents(this.listener);
        this.listener = null;
    }

    private class Platform {
        private final LivingEntity entity;
        private final Material materialPlatform;
        private final int sizePlatform;
        private final List<Block> platform;
        private int prevX;
        private int prevZ;
        private int prevDirX;
        private int prevDirY;
        private int prevDirZ;

        private Platform(LivingEntity entity, Material material, int size) {
            this.entity = entity;
            this.materialPlatform = material;
            this.sizePlatform = size;
            this.platform = new ArrayList<Block>();
            this.move();
        }

        private boolean move() {
            Block origin = this.entity.getLocation().subtract(0.0, 1.0, 0.0).getBlock();
            int dirX = 0;
            int dirY = 0;
            int dirZ = 0;
            int x = origin.getX();
            int z = origin.getZ();
            Vector dir = this.entity.getLocation().getDirection().setY(0).normalize();
            dirX = dir.getX() > 0.7 ? 1 : (dir.getX() < -0.7 ? -1 : 0);
            dirZ = dir.getZ() > 0.7 ? 1 : (dir.getZ() < -0.7 ? -1 : 0);
            double pitch = this.entity.getLocation().getPitch();
            dirY = this.prevDirY == 0 ? (pitch < -40.0 ? 1 : (pitch > 40.0 ? -1 : this.prevDirY)) : (this.prevDirY == 1 && pitch > -10.0 ? 0 : (this.prevDirY == -1 && pitch < 10.0 ? 0 : this.prevDirY));
            if (x != this.prevX || z != this.prevZ || dirX != this.prevDirX || dirY != this.prevDirY || dirZ != this.prevDirZ) {
                if (BlockUtils.isAir(origin.getType())) {
                    Block up = origin.getRelative(0, 1, 0);
                    if (up != null && (this.materialPlatform == Material.WOOD && up.getType() == Material.WOOD_STAIRS || this.materialPlatform == Material.COBBLESTONE && up.getType() == Material.COBBLESTONE_STAIRS)) {
                        origin = up;
                    } else {
                        Block down = origin.getRelative(0, -1, 0);
                        if (down != null && !BlockUtils.isAir(down.getType())) {
                            origin = down;
                        }
                    }
                }
                this.drawCarpet(origin, dirX, dirY, dirZ);
                this.prevX = x;
                this.prevZ = z;
                this.prevDirX = dirX;
                this.prevDirY = dirY;
                this.prevDirZ = dirZ;
                return true;
            }
            return false;
        }

        private boolean blockInPlatform(Block block) {
            return this.platform.contains(block);
        }

        public void remove() {
            this.platform.stream().forEachOrdered(b -> b.setType(Material.AIR));
        }

        private void drawCarpet(Block origin, int dirX, int dirY, int dirZ) {
            Block b;
            Material mat = this.materialPlatform;
            byte data = 0;
            if ((this.materialPlatform == Material.WOOD || this.materialPlatform == Material.COBBLESTONE) && dirY != 0) {
                boolean changed = false;
                if (dirY == -1) {
                    if (dirX == -1 && dirZ == 0) {
                        data = 0;
                        changed = true;
                    } else if (dirX == 1 && dirZ == 0) {
                        data = 1;
                        changed = true;
                    } else if (dirZ == -1 && dirX == 0) {
                        data = 2;
                        changed = true;
                    } else if (dirZ == 1 && dirX == 0) {
                        data = 3;
                        changed = true;
                    }
                } else if (dirY == 1) {
                    if (dirX == -1 && dirZ == 0) {
                        data = 1;
                        changed = true;
                    } else if (dirX == 1 && dirZ == 0) {
                        data = 0;
                        changed = true;
                    } else if (dirZ == -1 && dirX == 0) {
                        data = 3;
                        changed = true;
                    } else if (dirZ == 1 && dirX == 0) {
                        data = 2;
                        changed = true;
                    }
                }
                if (changed) {
                    if (this.materialPlatform == Material.WOOD) {
                        mat = Material.WOOD_STAIRS;
                    } else if (this.materialPlatform == Material.COBBLESTONE) {
                        mat = Material.COBBLESTONE_STAIRS;
                    }
                }
            }
            ArrayList<Block> blocks = new ArrayList<Block>();
            blocks.add(origin);
            for (int i = 1; i < this.sizePlatform; ++i) {
                b = origin.getRelative(dirX * i, dirY * i, dirZ * i);
                if (b == null) continue;
                blocks.add(b);
            }
            Iterator<Block> iter = this.platform.iterator();
            while (iter.hasNext()) {
                b = iter.next();
                if (blocks.contains(b)) continue;
                b.setType(Material.AIR);
                iter.remove();
            }
            for (Block b2 : blocks) {
                if (!this.platform.contains(b2) && !BlockUtils.isAir(b2.getType())) continue;
                BlockUtils.setTypeAndData(b2, mat, data, false);
                this.platform.add(b2);
            }
        }
    }

    public class WalkwayListener
    implements Listener {
        @EventHandler(priority=EventPriority.MONITOR)
        public void onPlayerMove(PlayerMoveEvent event) {
            Player player = event.getPlayer();
            Platform carpet = (Platform)WalkwaySpell.this.platforms.get(player.getUniqueId());
            if (carpet == null) {
                return;
            }
            boolean moved = carpet.move();
            if (moved) {
                WalkwaySpell.this.addUseAndChargeCost((LivingEntity)player);
            }
        }

        @EventHandler(ignoreCancelled=true)
        public void onBlockBreak(BlockBreakEvent event) {
            Block block = event.getBlock();
            for (Platform platform : WalkwaySpell.this.platforms.values()) {
                if (!platform.blockInPlatform(block)) continue;
                event.setCancelled(true);
                return;
            }
        }
    }
}

