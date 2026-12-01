/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;

public class OverBlockCondition
extends Condition {
    private int depth;
    private String blocks;
    private Set<Material> types;
    private List<Material> mats;

    @Override
    public boolean initialize(String var) {
        String[] split;
        try {
            String[] variable = var.split(";", 2);
            this.blocks = variable[0];
            this.depth = Integer.parseInt(variable[1]);
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
        catch (ArrayIndexOutOfBoundsException missingSemiColon) {
            MagicSpells.error("No ; seperator for depth was found!");
            return false;
        }
        if (this.blocks.isEmpty()) {
            MagicSpells.error("Didn't specify any blocks to compare with.");
            return false;
        }
        this.types = new HashSet<Material>();
        this.mats = new ArrayList<Material>();
        for (String s : split = this.blocks.split(",")) {
            Material mat = Util.getMaterial(s);
            if (mat == null || !mat.isBlock()) {
                return false;
            }
            this.types.add(mat);
            this.mats.add(mat);
        }
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(target, target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        Block block = location.clone().subtract(0.0, 1.0, 0.0).getBlock();
        for (int i = 0; i < this.depth; ++i) {
            if (this.types.contains(block.getType())) {
                for (Material m : this.mats) {
                    if (!m.equals((Object)block.getType())) continue;
                    return true;
                }
            }
            block = block.getRelative(BlockFace.DOWN);
        }
        return false;
    }
}

