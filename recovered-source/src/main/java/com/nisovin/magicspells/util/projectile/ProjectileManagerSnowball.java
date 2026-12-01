/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.Snowball
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Snowball;

public class ProjectileManagerSnowball
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return Snowball.class;
    }
}

