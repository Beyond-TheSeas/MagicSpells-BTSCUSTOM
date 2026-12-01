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

public class OwnedBuffActiveCondition
extends Condition {
    private BuffSpell buff;

    @Override
    public boolean initialize(String var) {
        Spell spell = MagicSpells.getSpellByInternalName(var);
        if (!(spell instanceof BuffSpell)) {
            return false;
        }
        this.buff = (BuffSpell)spell;
        return true;
    }

    @Override
    public boolean check(LivingEntity caster) {
        return this.isOwned(caster, caster);
    }

    @Override
    public boolean check(LivingEntity caster, LivingEntity target) {
        return this.isOwned(caster, target);
    }

    @Override
    public boolean check(LivingEntity caster, Location location) {
        return false;
    }

    private boolean isOwned(LivingEntity caster, LivingEntity target) {
        if (target == null) {
            return false;
        }
        return this.buff.isActiveAndNotExpired(target) && this.buff.getLastCaster(target).equals(caster);
    }
}

