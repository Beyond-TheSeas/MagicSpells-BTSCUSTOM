/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells;

import org.bukkit.entity.LivingEntity;

public interface TargetedEntitySpell {
    public boolean castAtEntity(LivingEntity var1, LivingEntity var2, float var3);

    public boolean castAtEntity(LivingEntity var1, float var2);
}

