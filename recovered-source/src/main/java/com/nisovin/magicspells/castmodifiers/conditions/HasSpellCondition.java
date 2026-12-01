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
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.castmodifiers.Condition;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class HasSpellCondition
extends Condition {
    private Spell spell;

    @Override
    public boolean initialize(String var) {
        Spell s = MagicSpells.getSpellByInternalName(var);
        if (s == null) {
            return false;
        }
        if (!(s instanceof Spell)) {
            return false;
        }
        this.spell = s;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        if (livingEntity instanceof Player) {
            return MagicSpells.getSpellbook((Player)livingEntity).hasSpell(this.spell);
        }
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

