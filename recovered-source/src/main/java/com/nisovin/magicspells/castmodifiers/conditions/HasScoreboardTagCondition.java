/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.Condition;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class HasScoreboardTagCondition
extends Condition {
    private String tag;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            return false;
        }
        this.tag = var;
        return true;
    }

    @Override
    public boolean check(LivingEntity caster) {
        return this.checkTags(caster, caster);
    }

    @Override
    public boolean check(LivingEntity caster, LivingEntity target) {
        return this.checkTags(caster, target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean checkTags(LivingEntity caster, LivingEntity target) {
        String localTag = this.tag;
        if (caster instanceof Player && localTag.contains("%")) {
            localTag = MagicSpells.doVariableReplacements((Player)caster, localTag);
        }
        return target.getScoreboardTags().contains(localTag);
    }
}

