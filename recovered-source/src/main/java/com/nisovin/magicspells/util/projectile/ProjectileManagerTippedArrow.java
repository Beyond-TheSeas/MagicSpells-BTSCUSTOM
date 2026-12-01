/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.TippedArrow
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.TippedArrow;

public class ProjectileManagerTippedArrow
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return TippedArrow.class;
    }
}

