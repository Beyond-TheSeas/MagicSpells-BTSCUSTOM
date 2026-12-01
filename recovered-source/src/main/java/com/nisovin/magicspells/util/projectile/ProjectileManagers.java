/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.util.projectile;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.projectile.ProjectileManager;
import com.nisovin.magicspells.util.projectile.ProjectileManagerArrow;
import com.nisovin.magicspells.util.projectile.ProjectileManagerDragonFireball;
import com.nisovin.magicspells.util.projectile.ProjectileManagerEgg;
import com.nisovin.magicspells.util.projectile.ProjectileManagerEnderPearl;
import com.nisovin.magicspells.util.projectile.ProjectileManagerFireball;
import com.nisovin.magicspells.util.projectile.ProjectileManagerFishHook;
import com.nisovin.magicspells.util.projectile.ProjectileManagerLargeFireball;
import com.nisovin.magicspells.util.projectile.ProjectileManagerLingeringPotion;
import com.nisovin.magicspells.util.projectile.ProjectileManagerLlamaSpit;
import com.nisovin.magicspells.util.projectile.ProjectileManagerShulkerBullet;
import com.nisovin.magicspells.util.projectile.ProjectileManagerSmallFireball;
import com.nisovin.magicspells.util.projectile.ProjectileManagerSnowball;
import com.nisovin.magicspells.util.projectile.ProjectileManagerSpectralArrow;
import com.nisovin.magicspells.util.projectile.ProjectileManagerSplashPotion;
import com.nisovin.magicspells.util.projectile.ProjectileManagerThrownExpBottle;
import com.nisovin.magicspells.util.projectile.ProjectileManagerThrownPotion;
import com.nisovin.magicspells.util.projectile.ProjectileManagerTippedArrow;
import com.nisovin.magicspells.util.projectile.ProjectileManagerWitherSkull;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class ProjectileManagers {
    private static final Map<String, Class<? extends ProjectileManager>> managerKeys = new HashMap<String, Class<? extends ProjectileManager>>();

    private static <E extends ProjectileManager> E constructProjectileManager(Class<E> clazz) {
        ProjectileManager ret = null;
        try {
            ret = (ProjectileManager)clazz.newInstance();
        }
        catch (IllegalAccessException | InstantiationException exception) {
            MagicSpells.debug(1, "Failed to instantiate ProjectileManager from class: " + clazz.getCanonicalName());
            MagicSpells.debug(1, "Cause of failure: " + exception.getClass().getSimpleName() + ", " + exception.getMessage());
        }
        return (E)ret;
    }

    private static <E extends ProjectileManager> void tryRegister(Class<E> clazz, String ... names) {
        if (clazz == null) {
            throw new NullPointerException("clazz");
        }
        E test = ProjectileManagers.constructProjectileManager(clazz);
        if (test == null) {
            MagicSpells.debug(1, "Could not register ProjectileManager class: " + clazz.getCanonicalName());
            MagicSpells.debug(1, "Failure at this point is unexpected, please ensure you're using the latest version of MagicSpells available.");
            return;
        }
        boolean safe = ((ProjectileManager)test).canBeUsed();
        if (!safe) {
            MagicSpells.debug(1, "Could not register ProjectileManager class: " + clazz.getCanonicalName());
            MagicSpells.debug(1, "This is because the handler detected this version of Spigot/Minecraft is unsupported for its operations.");
            return;
        }
        Arrays.stream(names).forEachOrdered(name -> managerKeys.put(name.toLowerCase(), clazz));
    }

    public static ProjectileManager getManager(String key) {
        Class<ProjectileManagerArrow> clazz = managerKeys.getOrDefault(key.toLowerCase(), ProjectileManagerArrow.class);
        return ProjectileManagers.constructProjectileManager(clazz);
    }

    static {
        ProjectileManagers.tryRegister(ProjectileManagerArrow.class, "arrow");
        ProjectileManagers.tryRegister(ProjectileManagerDragonFireball.class, "dragonfireball");
        ProjectileManagers.tryRegister(ProjectileManagerEgg.class, "egg");
        ProjectileManagers.tryRegister(ProjectileManagerEnderPearl.class, "enderpearl");
        ProjectileManagers.tryRegister(ProjectileManagerFireball.class, "fireball");
        ProjectileManagers.tryRegister(ProjectileManagerFishHook.class, "fishhook");
        ProjectileManagers.tryRegister(ProjectileManagerLargeFireball.class, "largefireball");
        ProjectileManagers.tryRegister(ProjectileManagerLingeringPotion.class, "lingeringpotion");
        ProjectileManagers.tryRegister(ProjectileManagerLlamaSpit.class, "llamaspit");
        ProjectileManagers.tryRegister(ProjectileManagerShulkerBullet.class, "shulkerbullet");
        ProjectileManagers.tryRegister(ProjectileManagerSmallFireball.class, "smallfireball");
        ProjectileManagers.tryRegister(ProjectileManagerSnowball.class, "snowball");
        ProjectileManagers.tryRegister(ProjectileManagerSpectralArrow.class, "spectralarrow");
        ProjectileManagers.tryRegister(ProjectileManagerSplashPotion.class, "splashpotion");
        ProjectileManagers.tryRegister(ProjectileManagerThrownExpBottle.class, "thrownexpbottle");
        ProjectileManagers.tryRegister(ProjectileManagerThrownPotion.class, "thrownpotion");
        ProjectileManagers.tryRegister(ProjectileManagerTippedArrow.class, "tippedarrow");
        ProjectileManagers.tryRegister(ProjectileManagerWitherSkull.class, "witherskull");
    }
}

