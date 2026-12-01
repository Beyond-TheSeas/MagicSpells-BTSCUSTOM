/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Fireball
 *  org.bukkit.entity.Projectile
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Projectile;

public class ProjectileManagerFireball
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return Fireball.class;
    }
}

