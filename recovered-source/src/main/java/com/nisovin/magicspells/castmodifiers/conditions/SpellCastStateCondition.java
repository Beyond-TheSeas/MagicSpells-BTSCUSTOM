/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.castmodifiers.IModifier;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class SpellCastStateCondition
extends Condition
implements IModifier {
    private Spell.SpellCastState state;

    @Override
    public boolean initialize(String var) {
        if (var == null) {
            return false;
        }
        try {
            this.state = Spell.SpellCastState.valueOf(var.trim().toUpperCase());
            return true;
        }
        catch (IllegalArgumentException badValueString) {
            MagicSpells.error("Invalid SpellCastState of \"" + var.trim() + "\" on this modifier var");
            return false;
        }
    }

    @Override
    public boolean apply(SpellCastEvent event) {
        return event.getSpellCastState() == this.state;
    }

    @Override
    public boolean apply(ManaChangeEvent event) {
        return false;
    }

    @Override
    public boolean apply(SpellTargetEvent event) {
        return false;
    }

    @Override
    public boolean apply(SpellTargetLocationEvent event) {
        return false;
    }

    @Override
    public boolean apply(MagicSpellsGenericPlayerEvent event) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

