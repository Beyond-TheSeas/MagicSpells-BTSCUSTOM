/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.command.BlockCommandSender
 *  org.bukkit.entity.Entity
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.util.MagicLocation;
import java.util.Objects;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.entity.Entity;

public class LocationUtil {
    public static boolean isSameWorld(Object loc1, Object loc2) {
        World world1 = LocationUtil.getWorld(loc1);
        if (world1 == null) {
            return false;
        }
        World world2 = LocationUtil.getWorld(loc2);
        if (world2 == null) {
            return false;
        }
        return world1.equals(world2);
    }

    public static boolean isSameBlock(Object loc1, Object loc2) {
        Location location1 = LocationUtil.getLocation(loc1);
        if (location1 == null) {
            return false;
        }
        Location location2 = LocationUtil.getLocation(loc2);
        if (location2 == null) {
            return false;
        }
        if (!Objects.equals(location1.getWorld(), location2.getWorld())) {
            return false;
        }
        if (location1.getBlockX() != location2.getBlockX()) {
            return false;
        }
        if (location1.getBlockY() != location2.getBlockY()) {
            return false;
        }
        return location1.getBlockZ() == location2.getBlockZ();
    }

    public static boolean isSameChunk(Object one, Object two) {
        Location location1 = LocationUtil.getLocation(one);
        if (location1 == null) {
            return false;
        }
        Location location2 = LocationUtil.getLocation(two);
        if (location2 == null) {
            return false;
        }
        if (location1.getBlockX() >> 4 != location2.getBlockX() >> 4) {
            return false;
        }
        if (location1.getBlockY() >> 4 != location2.getBlockY() >> 4) {
            return false;
        }
        if (location1.getBlockZ() >> 4 != location2.getBlockZ() >> 4) {
            return false;
        }
        return Objects.equals(location1.getWorld(), location2.getWorld());
    }

    public static double distanceSquared(Object one, Object two) {
        Location location1 = LocationUtil.getLocation(one);
        if (location1 == null) {
            return -1.0;
        }
        Location location2 = LocationUtil.getLocation(two);
        if (location2 == null) {
            return -1.0;
        }
        try {
            return location1.distanceSquared(location2);
        }
        catch (Exception exception) {
            return -1.0;
        }
    }

    public static boolean distanceLessThan(Object one, Object two, double distance) {
        double actualDistanceSquared = LocationUtil.distanceSquared(one, two);
        if (actualDistanceSquared == -1.0) {
            return false;
        }
        return actualDistanceSquared < distance * distance;
    }

    public static boolean distanceGreaterThan(Object one, Object two, double distance) {
        double actualDistanceSquared = LocationUtil.distanceSquared(one, two);
        if (actualDistanceSquared == -1.0) {
            return false;
        }
        return actualDistanceSquared > distance * distance;
    }

    public static boolean differentWorldDistanceGreaterThan(Object location1, Object location2, double distance) {
        Location loc1 = LocationUtil.getLocation(location1);
        if (loc1 == null) {
            return false;
        }
        Location loc2 = LocationUtil.getLocation(location2);
        if (loc2 == null) {
            return false;
        }
        if (!LocationUtil.isSameWorld(loc1, loc2)) {
            return true;
        }
        return LocationUtil.distanceGreaterThan(loc1, loc2, distance);
    }

    public static Location getLocation(Object object) {
        if (object == null) {
            return null;
        }
        if (object instanceof Location) {
            return (Location)object;
        }
        if (object instanceof Entity) {
            return ((Entity)object).getLocation();
        }
        if (object instanceof Block) {
            return ((Block)object).getLocation();
        }
        if (object instanceof MagicLocation) {
            return ((MagicLocation)object).getLocation();
        }
        if (object instanceof BlockCommandSender) {
            return LocationUtil.getLocation(((BlockCommandSender)object).getBlock());
        }
        return null;
    }

    public static World getWorld(Object object) {
        if (object == null) {
            return null;
        }
        if (object instanceof World) {
            return (World)object;
        }
        if (object instanceof Location) {
            return ((Location)object).getWorld();
        }
        if (object instanceof String) {
            return Bukkit.getServer().getWorld((String)object);
        }
        if (object instanceof Entity) {
            return ((Entity)object).getWorld();
        }
        if (object instanceof Block) {
            return ((Block)object).getWorld();
        }
        if (object instanceof MagicLocation) {
            return ((MagicLocation)object).getLocation().getWorld();
        }
        if (object instanceof BlockCommandSender) {
            return LocationUtil.getWorld(((BlockCommandSender)object).getBlock());
        }
        return null;
    }
}

