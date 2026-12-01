/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.sk89q.worldguard.LocalPlayer
 *  com.sk89q.worldguard.bukkit.BukkitPlayer
 *  com.sk89q.worldguard.protection.regions.ProtectedRegion
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package catt.snoop.magicspell112.conditions;

import catt.snoop.magicspell112.conditions.util.AbstractWorldGuardCondition;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.bukkit.BukkitPlayer;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class WorldGuardRegionMembershipCondition
extends AbstractWorldGuardCondition {
    private boolean ownerRequired = false;

    @Override
    public boolean initialize(String var) {
        if (!this.worldGuardEnabled()) {
            return false;
        }
        var = var.toLowerCase();
        this.ownerRequired = var.contains("owner");
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(target, target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.check(this.getTopPriorityRegion(location), livingEntity);
    }

    private boolean check(ProtectedRegion region, LivingEntity livingEntity) {
        if (region == null || livingEntity == null) {
            return false;
        }
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        BukkitPlayer localPlayer = new BukkitPlayer(this.worldGuard, (Player)livingEntity);
        return this.ownerRequired ? region.isOwner((LocalPlayer)localPlayer) : region.isMember((LocalPlayer)localPlayer);
    }
}

