/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.WitherSkull
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.WitherSkull;

public class ProjectileManagerWitherSkull
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return WitherSkull.class;
    }
}

