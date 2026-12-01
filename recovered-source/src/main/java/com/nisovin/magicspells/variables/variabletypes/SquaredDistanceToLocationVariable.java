/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.variables.variabletypes.DistanceToLocationVariable;
import org.bukkit.Location;

public class SquaredDistanceToLocationVariable
extends DistanceToLocationVariable {
    @Override
    protected double calculateReportedDistance(double multiplier, Location origin, Location target) {
        return target.distanceSquared(origin) * multiplier;
    }
}

