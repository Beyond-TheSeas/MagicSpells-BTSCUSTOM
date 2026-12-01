/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LargeFireball
 *  org.bukkit.entity.Projectile
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.LargeFireball;
import org.bukkit.entity.Projectile;

public class ProjectileManagerLargeFireball
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return LargeFireball.class;
    }
}

