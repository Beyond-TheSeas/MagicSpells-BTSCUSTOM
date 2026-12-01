/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package catt.snoop.magicspell112.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class IsNPCCondition
extends Condition {
    @Override
    public boolean initialize(String var) {
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return livingEntity.hasMetadata("NPC");
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return target.hasMetadata("NPC");
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

