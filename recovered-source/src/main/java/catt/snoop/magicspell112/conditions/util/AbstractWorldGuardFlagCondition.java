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
package catt.snoop.magicspell112.conditions.util;

import catt.snoop.magicspell112.conditions.util.AbstractWorldGuardCondition;
import com.sk89q.worldguard.LocalPlayer;
import com.sk89q.worldguard.bukkit.BukkitPlayer;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public abstract class AbstractWorldGuardFlagCondition
extends AbstractWorldGuardCondition {
    @Override
    public boolean initialize(String var) {
        if (!this.worldGuardEnabled()) {
            return false;
        }
        return this.parseVar(var);
    }

    protected abstract boolean parseVar(String var1);

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(livingEntity, target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        ProtectedRegion region = this.getTopPriorityRegion(location);
        BukkitPlayer localPlayer = new BukkitPlayer(this.worldGuard, (Player)livingEntity);
        return this.check(region, (LocalPlayer)localPlayer);
    }

    protected abstract boolean check(ProtectedRegion var1, LocalPlayer var2);
}

