/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.util;

import org.bukkit.entity.LivingEntity;

@FunctionalInterface
public interface ValidTargetChecker {
    public boolean isValidTarget(LivingEntity var1);
}

