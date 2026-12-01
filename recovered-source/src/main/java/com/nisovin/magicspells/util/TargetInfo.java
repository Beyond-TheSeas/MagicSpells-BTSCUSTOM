/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 */
package com.nisovin.magicspells.util;

import org.bukkit.entity.Entity;

public class TargetInfo<E extends Entity> {
    private final E target;
    private final float power;

    public TargetInfo(E target, float power) {
        this.target = target;
        this.power = power;
    }

    public E getTarget() {
        return this.target;
    }

    public float getPower() {
        return this.power;
    }
}

