/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 */
package catt.snoop.magicspell112.worldguard;

import catt.snoop.magicspell112.worldguard.NoMagicZone;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;

public class NoMagicZoneCuboid
extends NoMagicZone {
    private String worldName;
    private int minX;
    private int minY;
    private int minZ;
    private int maxX;
    private int maxY;
    private int maxZ;

    @Override
    public void initialize(ConfigurationSection config) {
        this.worldName = config.getString("world", "");
        String[] p1 = config.getString("point1", "0,0,0").replace(" ", "").split(",");
        String[] p2 = config.getString("point2", "0,0,0").replace(" ", "").split(",");
        int x1 = Integer.parseInt(p1[0]);
        int y1 = Integer.parseInt(p1[1]);
        int z1 = Integer.parseInt(p1[2]);
        int x2 = Integer.parseInt(p2[0]);
        int y2 = Integer.parseInt(p2[1]);
        int z2 = Integer.parseInt(p2[2]);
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
    }

    @Override
    public boolean inZone(Location location) {
        if (!this.worldName.equalsIgnoreCase(location.getWorld().getName())) {
            return false;
        }
        int x = location.getBlockX();
        int y = location.getBlockY();
        int z = location.getBlockZ();
        return this.minX <= x && x <= this.maxX && this.minY <= y && y <= this.maxY && this.minZ <= z && z <= this.maxZ;
    }
}

