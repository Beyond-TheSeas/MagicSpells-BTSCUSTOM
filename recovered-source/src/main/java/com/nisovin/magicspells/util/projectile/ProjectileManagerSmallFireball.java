/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.SmallFireball
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.SmallFireball;

public class ProjectileManagerSmallFireball
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return SmallFireball.class;
    }
}

