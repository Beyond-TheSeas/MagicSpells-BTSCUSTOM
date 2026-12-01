/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Animals
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Monster
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.entity.Animals;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Monster;
import org.bukkit.entity.Player;

public class EntityTypeCondition
extends Condition {
    private boolean player = false;
    private boolean monster = false;
    private boolean animal = false;
    private final Set<EntityType> types = new HashSet<EntityType>();

    @Override
    public boolean initialize(String var) {
        String[] vars;
        block10: for (String v : vars = var.replace(" ", "").split(",")) {
            switch (v.toLowerCase()) {
                case "player": {
                    this.player = true;
                    continue block10;
                }
                case "monster": {
                    this.monster = true;
                    continue block10;
                }
                case "animal": {
                    this.animal = true;
                    continue block10;
                }
                default: {
                    EntityType type = Util.getEntityType(v);
                    if (type == null) continue block10;
                    this.types.add(type);
                }
            }
        }
        return this.player || this.monster || this.animal || !this.types.isEmpty();
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        if (this.player && target instanceof Player) {
            return true;
        }
        if (this.monster && target instanceof Monster) {
            return true;
        }
        if (this.animal && target instanceof Animals) {
            return true;
        }
        return this.types.contains(target.getType());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

