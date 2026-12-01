/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LingeringPotion
 *  org.bukkit.entity.Projectile
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.util.projectile.ProjectileManager;
import org.bukkit.entity.LingeringPotion;
import org.bukkit.entity.Projectile;

public class ProjectileManagerLingeringPotion
extends ProjectileManager {
    @Override
    public Class<? extends Projectile> getProjectileClass() {
        return LingeringPotion.class;
    }
}

