/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.util.ConfigReaderUtil;
import com.nisovin.magicspells.util.LocationUtil;
import com.nisovin.magicspells.util.MagicLocation;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.variables.Variable;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class DistanceToLocationVariable
extends Variable {
    protected boolean crossWorld = false;
    protected MagicLocation targetLocation;
    protected double crossWorldDistanceMultiplier = 1.0;

    @Override
    protected void init() {
        super.init();
        this.permanent = false;
    }

    @Override
    public double getValue(String player) {
        Player p = PlayerNameUtils.getPlayer(player);
        if (p == null) {
            return this.defaultValue;
        }
        Location originLocation = p.getLocation();
        if (originLocation == null) {
            return this.defaultValue;
        }
        Location targetLoc = this.targetLocation.getLocation();
        if (targetLoc == null) {
            return this.defaultValue;
        }
        if (!this.crossWorld && !LocationUtil.isSameWorld(originLocation, targetLoc)) {
            return this.defaultValue;
        }
        double multiplier = !LocationUtil.isSameWorld(originLocation, targetLoc) ? this.crossWorldDistanceMultiplier : 1.0;
        targetLoc.setWorld(originLocation.getWorld());
        return this.calculateReportedDistance(multiplier, originLocation, targetLoc);
    }

    @Override
    public void set(String player, double amount) {
    }

    @Override
    public void reset(String player) {
    }

    @Override
    public void loadExtraData(ConfigurationSection section) {
        super.loadExtraData(section);
        this.crossWorld = section.getBoolean("cross-world", false);
        this.targetLocation = ConfigReaderUtil.readLocation(section, "target-location", "world,0,0,0");
        this.crossWorldDistanceMultiplier = section.getDouble("cross-world-distance-multiplier", 1.0);
    }

    protected double calculateReportedDistance(double multiplier, Location origin, Location target) {
        return target.distance(origin) * multiplier;
    }
}

