/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.FishHook
 *  org.bukkit.entity.Projectile
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.FishHook;
import org.bukkit.entity.Projectile;

public class ProjectileManagerFishHook
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return FishHook.class;
    }
}

