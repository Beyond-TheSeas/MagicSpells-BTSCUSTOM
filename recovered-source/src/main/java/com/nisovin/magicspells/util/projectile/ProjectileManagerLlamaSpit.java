/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LlamaSpit
 *  org.bukkit.entity.Projectile
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.LlamaSpit;
import org.bukkit.entity.Projectile;

public class ProjectileManagerLlamaSpit
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return LlamaSpit.class;
    }
}

