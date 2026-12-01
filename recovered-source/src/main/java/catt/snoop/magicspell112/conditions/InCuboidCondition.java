/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.entity.LivingEntity
 */
package catt.snoop.magicspell112.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;

public class InCuboidCondition
extends Condition {
    private String worldName;
    private int minX;
    private int minY;
    private int minZ;
    private int maxX;
    private int maxY;
    private int maxZ;

    @Override
    public boolean initialize(String var) {
        try {
            String[] split = var.split(",");
            this.worldName = split[0];
            int x1 = Integer.parseInt(split[1]);
            int y1 = Integer.parseInt(split[2]);
            int z1 = Integer.parseInt(split[3]);
            int x2 = Integer.parseInt(split[4]);
            int y2 = Integer.parseInt(split[5]);
            int z2 = Integer.parseInt(split[6]);
            if (x1 < x2) {
                this.minX = x1;
                this.maxX = x2;
            } else {
                this.minX = x2;
                this.maxX = x1;
            }
            if (y1 < y2) {
                this.minY = y1;
                this.maxY = y2;
            } else {
                this.minY = y2;
                this.maxY = y1;
            }
            if (z1 < z2) {
                this.minZ = z1;
                this.maxZ = z2;
            } else {
                this.minZ = z2;
                this.maxZ = z1;
            }
            return true;
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return false;
        }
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
        World world = Bukkit.getWorld((String)this.worldName);
        if (world == null) {
            return false;
        }
        if (!world.equals(location.getWorld())) {
            return false;
        }
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        return this.minX <= x && x <= this.maxX && this.minY <= y && y <= this.maxY && this.minZ <= z && z <= this.maxZ;
    }
}

