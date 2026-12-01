/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockState
 */
package com.nisovin.magicspells.util;

import java.util.ArrayList;
import java.util.List;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;

public class BlockPlatform {
    private final Material platformType;
    private final Material replaceType;
    private Block center;
    private final int size;
    private final boolean moving;
    private final String type;
    private List<Block> blocks;

    public BlockPlatform(Material platformType, Material replaceType, Block center, int size, boolean moving, String type) {
        this.platformType = platformType;
        this.replaceType = replaceType;
        this.center = center;
        this.size = size;
        this.moving = moving;
        this.type = type;
        if (moving) {
            this.blocks = new ArrayList<Block>();
        }
        this.createPlatform();
    }

    public void createPlatform() {
        Block block;
        ArrayList<Block> platform = new ArrayList<Block>();
        if (this.type.equals("square")) {
            int cx = this.center.getX();
            int cy = this.center.getY();
            int cz = this.center.getZ();
            World world = this.center.getWorld();
            int max = world.getMaxHeight();
            for (int x = cx - this.size; x <= cx + this.size; ++x) {
                for (int z = cz - this.size; z <= cz + this.size; ++z) {
                    block = world.getBlockAt(x, cy, z);
                    Block above = block.getRelative(0, 1, 0);
                    if ((block.getType() != this.replaceType || cy < max - 1 && (this.blocks == null || !this.blocks.contains(above)) && above.getType() != Material.AIR) && (this.blocks == null || !this.blocks.contains(block))) continue;
                    platform.add(block);
                }
            }
        } else if (this.type.equals("cube")) {
            for (int x = this.center.getX() - this.size; x <= this.center.getX() + this.size; ++x) {
                for (int y = this.center.getY() - this.size; y <= this.center.getY() + this.size; ++y) {
                    for (int z = this.center.getZ() - this.size; z <= this.center.getZ() + this.size; ++z) {
                        block = this.center.getWorld().getBlockAt(x, y, z);
                        if (block.getType() != this.replaceType && (this.blocks == null || !this.blocks.contains(block))) continue;
                        platform.add(block);
                    }
                }
            }
        }
        if (this.moving && this.blocks != null) {
            for (Block block2 : this.blocks) {
                if (platform.contains(block2) || block2.getType() != this.platformType) continue;
                BlockState state = block2.getState();
                state.setType(this.replaceType);
                state.update(true, false);
            }
        }
        for (Block block3 : platform) {
            if (this.blocks != null && this.blocks.contains(block3)) continue;
            BlockState state = block3.getState();
            state.setType(this.platformType);
            state.update(true, false);
        }
        if (this.moving) {
            this.blocks = platform;
        }
    }

    public boolean movePlatform(Block center) {
        return this.movePlatform(center, false);
    }

    public boolean movePlatform(Block center, boolean force) {
        if (force || this.isMoved(center)) {
            this.center = center;
            this.createPlatform();
            return true;
        }
        return false;
    }

    public boolean isMoved(Block newCenter) {
        return this.isMoved(newCenter, true);
    }

    public boolean isMoved(Block newCenter, boolean allowDown) {
        if (!allowDown && newCenter.getY() < this.center.getY()) {
            return false;
        }
        return !newCenter.getLocation().equals((Object)this.center.getLocation());
    }

    public boolean blockInPlatform(Block block) {
        return this.blocks.contains(block);
    }

    public void destroyPlatform() {
        if (this.moving) {
            for (Block block : this.blocks) {
                if (block.getType() != this.platformType) continue;
                BlockState state = block.getState();
                state.setType(this.replaceType);
                state.update(true, false);
            }
        }
        this.blocks = null;
    }

    public Block getCenter() {
        return this.center;
    }
}

