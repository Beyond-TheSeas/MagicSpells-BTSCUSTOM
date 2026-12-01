/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers;

import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public abstract class Condition {
    public abstract boolean initialize(String var1);

    public abstract boolean check(LivingEntity var1);

    public abstract boolean check(LivingEntity var1, LivingEntity var2);

    public abstract boolean check(LivingEntity var1, Location var2);
}

