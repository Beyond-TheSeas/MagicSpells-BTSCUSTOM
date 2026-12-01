/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public interface TargetedLocationSpell {
    public boolean castAtLocation(LivingEntity var1, Location var2, float var3);

    public boolean castAtLocation(Location var1, float var2);
}

