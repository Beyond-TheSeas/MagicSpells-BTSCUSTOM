/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import catt.snoop.magicspell112.mana.ManaChangeEvent;
import com.nisovin.magicspells.castmodifiers.IModifier;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class PowerCondition
extends OperatorCondition
implements IModifier {
    private float power;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        try {
            this.power = Float.parseFloat(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean apply(SpellCastEvent event) {
        return this.power(event.getPower());
    }

    @Override
    public boolean apply(ManaChangeEvent event) {
        return false;
    }

    @Override
    public boolean apply(SpellTargetEvent event) {
        return this.power(event.getPower());
    }

    @Override
    public boolean apply(SpellTargetLocationEvent event) {
        return this.power(event.getPower());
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

    public boolean power(float spellPower) {
        if (this.equals) {
            return spellPower == this.power;
        }
        if (this.moreThan) {
            return spellPower > this.power;
        }
        if (this.lessThan) {
            return spellPower < this.power;
        }
        return false;
    }
}

