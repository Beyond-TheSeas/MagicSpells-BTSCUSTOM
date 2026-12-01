/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellEvent;
import com.nisovin.magicspells.util.SpellReagents;
import org.bukkit.entity.LivingEntity;

public class SpellCastedEvent
extends SpellEvent {
    private final Spell.SpellCastState state;
    private final float cooldown;
    private final SpellReagents reagents;
    private final float power;
    private final String[] args;
    private final Spell.PostCastAction action;

    public SpellCastedEvent(Spell spell, LivingEntity caster, Spell.SpellCastState state, float power, String[] args2, float cooldown, SpellReagents reagents, Spell.PostCastAction action) {
        super(spell, caster);
        this.state = state;
        this.cooldown = cooldown;
        this.reagents = reagents;
        this.power = power;
        this.args = args2;
        this.action = action;
    }

    public Spell.SpellCastState getSpellCastState() {
        return this.state;
    }

    public float getCooldown() {
        return this.cooldown;
    }

    public SpellReagents getReagents() {
        return this.reagents;
    }

    public float getPower() {
        return this.power;
    }

    public String[] getSpellArgs() {
        return this.args;
    }

    public Spell.PostCastAction getPostCastAction() {
        return this.action;
    }
}

