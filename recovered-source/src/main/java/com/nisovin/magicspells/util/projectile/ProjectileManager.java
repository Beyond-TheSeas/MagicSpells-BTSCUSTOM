/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Projectile
 *  org.bukkit.projectiles.ProjectileSource
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.MagicSpells;
import org.bukkit.entity.Projectile;
import org.bukkit.projectiles.ProjectileSource;
import org.bukkit.util.Vector;

public abstract class ProjectileManager {
    public boolean canBeUsed() {
        try {
            this.testUsability();
            return true;
        }
        catch (Exception e) {
            return false;
        }
    }

    protected void testUsability() {
        if (this.getProjectileClass().getName().contains("class names cannot contain spaces")) {
            MagicSpells.error("MagicSpells encountered a class with spaces in its name:  " + this.getProjectileClass().getCanonicalName());
        }
    }

    public abstract Class<? extends Projectile> getProjectileClass();

    public Projectile launchProjectile(ProjectileSource source, Vector velocity) {
        return source.launchProjectile(this.getProjectileClass(), velocity);
    }

    public Projectile launchProjectile(ProjectileSource source) {
        return source.launchProjectile(this.getProjectileClass());
    }
}

