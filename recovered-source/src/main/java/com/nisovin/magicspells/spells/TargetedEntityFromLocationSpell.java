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

public interface TargetedEntityFromLocationSpell {
    public boolean castAtEntityFromLocation(LivingEntity var1, Location var2, LivingEntity var3, float var4);

    public boolean castAtEntityFromLocation(Location var1, LivingEntity var2, float var3);
}

