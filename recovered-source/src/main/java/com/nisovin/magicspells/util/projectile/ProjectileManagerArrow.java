/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Arrow
 *  org.bukkit.entity.Projectile
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.Arrow;
import org.bukkit.entity.Projectile;

public class ProjectileManagerArrow
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return Arrow.class;
    }
}

