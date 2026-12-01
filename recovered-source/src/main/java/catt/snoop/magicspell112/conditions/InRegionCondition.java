/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.sk89q.worldedit.Vector
 *  com.sk89q.worldguard.bukkit.WorldGuardPlugin
 *  com.sk89q.worldguard.protection.managers.RegionManager
 *  com.sk89q.worldguard.protection.regions.ProtectedRegion
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.entity.LivingEntity
 */
package catt.snoop.magicspell112.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.compat.CompatBasics;
import com.sk89q.worldedit.Vector;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;

public class InRegionCondition
extends Condition {
    private WorldGuardPlugin worldGuard;
    private String worldName;
    private String regionName;
    private ProtectedRegion region;

    @Override
    public boolean initialize(String var) {
        if (var == null) {
            return false;
        }
        this.worldGuard = (WorldGuardPlugin)CompatBasics.getPlugin("WorldGuard");
        if (this.worldGuard == null || !this.worldGuard.isEnabled()) {
            return false;
        }
        String[] split = var.split(":");
        if (split.length == 2) {
            this.worldName = split[0];
            this.regionName = split[1];
            return true;
        }
        return false;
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
        if (this.region == null) {
            World world = Bukkit.getWorld((String)this.worldName);
            if (world == null) {
                return false;
            }
            if (!world.equals(location.getWorld())) {
                return false;
            }
            RegionManager regionManager = this.worldGuard.getRegionManager(world);
            if (regionManager == null) {
                return false;
            }
            this.region = regionManager.getRegion(this.regionName);
        }
        if (this.region == null) {
            return false;
        }
        return this.region.contains(new Vector(location.getX(), location.getY(), location.getZ()));
    }
}

