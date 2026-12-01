/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockState
 *  org.bukkit.entity.FallingBlock
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.handlers.DebugHandler;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.inventory.ItemStack;

public class BlockUtils {
    public static List<Block> getNearbyBlocks(Location location, int radius, int height) {
        ArrayList<Block> blocks = new ArrayList<Block>();
        for (int x = location.getBlockX() - radius; x <= location.getBlockX() + radius; ++x) {
            for (int y = location.getBlockY() - height; y <= location.getBlockY() + height; ++y) {
                for (int z = location.getBlockZ() - radius; z <= location.getBlockZ() + radius; ++z) {
                    blocks.add(location.getWorld().getBlockAt(x, y, z));
                }
            }
        }
        return blocks;
    }

    public static boolean isTransparent(Spell spell, Block block) {
        return spell.getLosTransparentBlocks().contains(block.getType());
    }

    public static Block getTargetBlock(Spell spell, LivingEntity entity, int range) {
        try {
            if (spell != null) {
                return entity.getTargetBlock(spell.getLosTransparentBlocks(), range);
            }
            return entity.getTargetBlock(MagicSpells.getTransparentBlocks(), range);
        }
        catch (IllegalStateException e) {
            DebugHandler.debugIllegalState(e);
            return null;
        }
    }

    public static List<Block> getLastTwoTargetBlock(Spell spell, LivingEntity entity, int range) {
        try {
            return entity.getLastTwoTargetBlocks(spell.getLosTransparentBlocks(), range);
        }
        catch (IllegalStateException e) {
            DebugHandler.debugIllegalState(e);
            return null;
        }
    }

    public static void setTypeAndData(Block block, Material material, byte data, boolean physics) {
        block.setTypeIdAndData(material.getId(), data, physics);
    }

    public static void setBlockFromFallingBlock(Block block, FallingBlock fallingBlock, boolean physics) {
        block.setTypeIdAndData(fallingBlock.getBlockId(), fallingBlock.getBlockData(), physics);
    }

    public static int getGrowthLevel(Block block) {
        return block.getData();
    }

    public static void setGrowthLevel(Block block, int level) {
        block.setData((byte)level);
    }

    public static int getWaterLevel(BlockState blockState) {
        return blockState.getRawData();
    }

    public static boolean isChest(Block block) {
        return BlockUtils.isChest(block.getType());
    }

    public static boolean isChest(Material m) {
        switch (m) {
            case CHEST: 
            case TRAPPED_CHEST: {
                return true;
            }
        }
        return false;
    }

    public static boolean isPathable(Block block) {
        return BlockUtils.isPathable(block.getType());
    }

    public static boolean isAir(ItemStack item) {
        return BlockUtils.isAir(item.getType());
    }

    public static boolean isAir(Material m) {
        return m == Material.AIR || m.name().contains("_AIR");
    }

    public static boolean isBed(Material m) {
        return m.name().contains("_BED");
    }

    public static boolean isWoodDoor(Material m) {
        switch (m) {
            case WOOD_DOOR: 
            case WOODEN_DOOR: 
            case ACACIA_DOOR: 
            case JUNGLE_DOOR: 
            case SPRUCE_DOOR: 
            case DARK_OAK_DOOR: 
            case BIRCH_DOOR: {
                return true;
            }
        }
        return false;
    }

    public static boolean isWoodButton(Material m) {
        return m == Material.WOOD_BUTTON;
    }

    public static boolean isWoodTrapdoor(Material m) {
        return m == Material.TRAP_DOOR;
    }

    public static boolean isPathable(Material mat) {
        String name = mat.name();
        if (name.contains("SIGN")) {
            return true;
        }
        if (name.contains("CARPET")) {
            return true;
        }
        if (name.contains("PRESSURE_PLATE")) {
            return true;
        }
        if (name.contains("BUTTON")) {
            return true;
        }
        if (name.contains("TULIP")) {
            return true;
        }
        if (name.contains("SAPLING")) {
            return true;
        }
        if (name.contains("FAN")) {
            return true;
        }
        if (name.contains("RAIL")) {
            return true;
        }
        if (name.contains("AIR")) {
            return true;
        }
        if (name.contains("GRASS_PATH")) {
            return true;
        }
        switch (mat) {
            case AIR: 
            case WATER: 
            case LONG_GRASS: 
            case GRASS: 
            case DEAD_BUSH: 
            case WATER_LILY: 
            case BROWN_MUSHROOM: 
            case RED_ROSE: 
            case YELLOW_FLOWER: 
            case RED_MUSHROOM: 
            case TORCH: 
            case FIRE: 
            case REDSTONE_WIRE: 
            case WHEAT: 
            case LADDER: 
            case LEVER: 
            case REDSTONE_TORCH_OFF: 
            case REDSTONE_TORCH_ON: 
            case SNOW: 
            case SUGAR_CANE: 
            case VINE: 
            case NETHER_WART_BLOCK: {
                return true;
            }
        }
        return false;
    }

    public static boolean isSafeToStand(Location location) {
        if (!BlockUtils.isPathable(location.getBlock())) {
            return false;
        }
        if (!BlockUtils.isPathable(location.add(0.0, 1.0, 0.0).getBlock())) {
            return false;
        }
        return !BlockUtils.isPathable(location.subtract(0.0, 2.0, 0.0).getBlock()) || !BlockUtils.isPathable(location.subtract(0.0, 1.0, 0.0).getBlock());
    }
}

