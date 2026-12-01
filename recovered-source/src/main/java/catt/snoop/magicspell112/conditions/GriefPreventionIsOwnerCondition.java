/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  me.ryanhamshire.GriefPrevention.Claim
 *  me.ryanhamshire.GriefPrevention.GriefPrevention
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package catt.snoop.magicspell112.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import me.ryanhamshire.GriefPrevention.Claim;
import me.ryanhamshire.GriefPrevention.GriefPrevention;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class GriefPreventionIsOwnerCondition
extends Condition {
    @Override
    public boolean initialize(String var) {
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
        if (livingEntity == null) {
            return false;
        }
        Claim currentClaim = GriefPrevention.instance.dataStore.getClaimAt(location, false, null);
        if (currentClaim == null) {
            return false;
        }
        return livingEntity.getUniqueId().equals(currentClaim.ownerID);
    }
}

