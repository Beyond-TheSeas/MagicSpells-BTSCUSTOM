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
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class OnCooldownCondition
extends Condition {
    private Spell spell;

    @Override
    public boolean initialize(String var) {
        this.spell = MagicSpells.getSpellByInternalName(var);
        return this.spell != null;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.spell.onCooldown(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.spell.onCooldown(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

