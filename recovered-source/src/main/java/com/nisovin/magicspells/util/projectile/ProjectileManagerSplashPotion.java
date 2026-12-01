/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.SplashPotion
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.SplashPotion;

public class ProjectileManagerSplashPotion
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return SplashPotion.class;
    }
}

