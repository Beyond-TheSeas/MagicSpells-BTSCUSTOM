/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Creature
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;

public class TargetingCondition
extends Condition {
    private Set<EntityType> allowedTypes;
    private boolean anyType = false;
    private boolean targetingCaster = false;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            this.anyType = true;
            return true;
        }
        if (var.equalsIgnoreCase("caster")) {
            this.targetingCaster = true;
            return true;
        }
        String[] entityTypes = var.split(",");
        this.allowedTypes = new HashSet<EntityType>();
        for (String type : entityTypes) {
            EntityType entityType = Util.getEntityType(type);
            if (entityType == null) continue;
            this.allowedTypes.add(entityType);
        }
        return !this.allowedTypes.isEmpty();
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        if (!(target instanceof Creature)) {
            return false;
        }
        LivingEntity creatureTarget = ((Creature)target).getTarget();
        if (creatureTarget != null) {
            if (this.anyType) {
                return true;
            }
            if (this.targetingCaster && creatureTarget.equals(livingEntity)) {
                return true;
            }
            return this.allowedTypes.contains(creatureTarget.getType());
        }
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

