/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.EnderPearl
 *  org.bukkit.entity.Projectile
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.EnderPearl;
import org.bukkit.entity.Projectile;

public class ProjectileManagerEnderPearl
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return EnderPearl.class;
    }
}

