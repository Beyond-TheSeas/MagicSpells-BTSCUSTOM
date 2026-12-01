/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.castmodifiers.IModifier;
import com.nisovin.magicspells.events.MagicSpellsGenericPlayerEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class SpellTagCondition
extends Condition
implements IModifier {
    private String tag;

    @Override
    public boolean initialize(String var) {
        if (var == null) {
            return false;
        }
        this.tag = var.trim();
        return true;
    }

    @Override
    public boolean apply(SpellCastEvent event) {
        return this.checkSpell(event.getSpell());
    }

    @Override
    public boolean apply(ManaChangeEvent event) {
        return false;
    }

    @Override
    public boolean apply(SpellTargetEvent event) {
        return this.checkSpell(event.getSpell());
    }

    @Override
    public boolean apply(SpellTargetLocationEvent event) {
        return this.checkSpell(event.getSpell());
    }

    @Override
    public boolean apply(MagicSpellsGenericPlayerEvent event) {
        return false;
    }

    private boolean checkSpell(Spell spell) {
        if (spell == null) {
            return false;
        }
        Set<String> tags = spell.getTags();
        return this.checkWithTags(tags);
    }

    private boolean checkWithTags(Set<String> tags) {
        return this.tag != null && tags.contains(this.tag);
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

