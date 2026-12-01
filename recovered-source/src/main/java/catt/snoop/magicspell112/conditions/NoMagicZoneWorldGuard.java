/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.sk89q.worldguard.bukkit.WorldGuardPlugin
 *  com.sk89q.worldguard.protection.managers.RegionManager
 *  com.sk89q.worldguard.protection.regions.ProtectedRegion
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.configuration.ConfigurationSection
 */
package catt.snoop.magicspell112.conditions;

import catt.snoop.magicspell112.worldguard.NoMagicZone;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.compat.CompatBasics;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public class NoMagicZoneWorldGuard
extends NoMagicZone {
    private String worldName;
    private String regionName;
    private ProtectedRegion region;
    private WorldGuardPlugin worldGuard;
    private boolean global = false;

    @Override
    public void initialize(ConfigurationSection config) {
        this.worldName = config.getString("world", "");
        this.regionName = config.getString("region", "");
        if (CompatBasics.pluginEnabled("WorldGuard")) {
            this.worldGuard = (WorldGuardPlugin)CompatBasics.getPlugin("WorldGuard");
        }
        if (this.worldGuard == null) {
            return;
        }
        World w = Bukkit.getServer().getWorld(this.worldName);
        if (w == null) {
            return;
        }
        RegionManager rm = this.worldGuard.getRegionManager(w);
        if (rm != null) {
            this.region = rm.getRegion(this.regionName);
        }
        if (this.regionName.toLowerCase().contains("global")) {
            this.global = true;
        }
    }

    @Override
    public boolean inZone(Location location) {
        if (!this.worldName.equals(location.getWorld().getName())) {
            return false;
        }
        if (this.region == null && !this.global) {
            MagicSpells.error("Failed to access WorldGuard region '" + this.regionName + "'");
            return false;
        }
        if (this.global) {
            return true;
        }
        return this.region.contains(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }
}

