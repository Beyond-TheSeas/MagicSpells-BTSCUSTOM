/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.sk89q.worldedit.Vector
 *  com.sk89q.worldguard.bukkit.WorldGuardPlugin
 *  com.sk89q.worldguard.protection.ApplicableRegionSet
 *  com.sk89q.worldguard.protection.managers.RegionManager
 *  com.sk89q.worldguard.protection.regions.ProtectedRegion
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 */
package catt.snoop.magicspell112.conditions.util;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.sk89q.worldedit.Vector;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;

public abstract class AbstractWorldGuardCondition
extends Condition {
    protected WorldGuardPlugin worldGuard;

    protected boolean worldGuardEnabled() {
        this.worldGuard = (WorldGuardPlugin)Bukkit.getPluginManager().getPlugin("WorldGuard");
        return this.worldGuard != null && this.worldGuard.isEnabled();
    }

    protected RegionManager getRegionManager(World world) {
        return this.worldGuard.getRegionManager(world);
    }

    protected ApplicableRegionSet getRegion(Location loc) {
        return this.getRegionManager(loc.getWorld()).getApplicableRegions(new Vector(loc.getX(), loc.getY(), loc.getZ()));
    }

    protected ProtectedRegion getTopPriorityRegion(Location loc) {
        ApplicableRegionSet regions = this.getRegion(loc);
        ProtectedRegion topRegion = null;
        int topPriority = Integer.MIN_VALUE;
        for (ProtectedRegion region : regions) {
            if (region.getPriority() <= topPriority) continue;
            topRegion = region;
            topPriority = region.getPriority();
        }
        return topRegion;
    }
}

