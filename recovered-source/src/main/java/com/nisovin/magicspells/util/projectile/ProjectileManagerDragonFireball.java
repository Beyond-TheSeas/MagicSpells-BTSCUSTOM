/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.DragonFireball
 *  org.bukkit.entity.Projectile
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.DragonFireball;
import org.bukkit.entity.Projectile;

public class ProjectileManagerDragonFireball
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return DragonFireball.class;
    }
}

