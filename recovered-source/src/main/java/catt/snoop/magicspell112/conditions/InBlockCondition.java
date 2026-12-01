/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.LivingEntity
 */
package catt.snoop.magicspell112.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;

public class InBlockCondition
extends Condition {
    private Set<Material> materials;
    private Material material;

    @Override
    public boolean initialize(String var) {
        if (var.contains(",")) {
            String[] split;
            this.materials = new HashSet<Material>();
            for (String s : split = var.split(",")) {
                Material mat = Util.getMaterial(s);
                if (mat == null) {
                    return false;
                }
                if (!mat.isBlock()) {
                    return false;
                }
                this.materials.add(mat);
            }
            return true;
        }
        this.material = Util.getMaterial(var);
        if (this.material == null) {
            return false;
        }
        return this.material.isBlock();
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.inBlock(livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.inBlock(target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.inBlock(location);
    }

    private boolean inBlock(Location location) {
        Block block = location.getBlock();
        if (this.material != null) {
            return this.material.equals((Object)block.getType());
        }
        return this.materials.contains(block.getType());
    }
}

