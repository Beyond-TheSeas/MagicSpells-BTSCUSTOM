/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.spells.instant.LeapSpell;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class LeapingCondition
extends Condition {
    private LeapSpell leapSpell;

    @Override
    public boolean initialize(String var) {
        Spell spell = MagicSpells.getSpellByInternalName(var);
        if (!(spell instanceof LeapSpell)) {
            return false;
        }
        this.leapSpell = (LeapSpell)spell;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.leapSpell.isJumping(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.leapSpell.isJumping(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

