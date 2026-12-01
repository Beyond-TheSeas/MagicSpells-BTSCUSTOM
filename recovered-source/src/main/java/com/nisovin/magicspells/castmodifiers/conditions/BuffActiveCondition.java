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
import com.nisovin.magicspells.spells.BuffSpell;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class BuffActiveCondition
extends Condition {
    private BuffSpell buff;

    @Override
    public boolean initialize(String var) {
        Spell spell = MagicSpells.getSpellByInternalName(var);
        if (spell instanceof BuffSpell) {
            this.buff = (BuffSpell)spell;
            return true;
        }
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.buff.isActiveAndNotExpired(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

