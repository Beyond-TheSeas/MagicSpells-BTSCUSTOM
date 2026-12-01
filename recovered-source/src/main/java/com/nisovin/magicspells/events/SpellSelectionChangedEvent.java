/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.events.SpellEvent;
import com.nisovin.magicspells.util.CastItem;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class SpellSelectionChangedEvent
extends SpellEvent {
    private final CastItem castItem;
    private final Spellbook spellbook;

    public SpellSelectionChangedEvent(Spell spell, Player caster, CastItem castItem, Spellbook spellbook) {
        super(spell, (LivingEntity)caster);
        this.castItem = castItem;
        this.spellbook = spellbook;
    }

    public CastItem getCastItem() {
        return this.castItem;
    }

    public Spellbook getSpellbook() {
        return this.spellbook;
    }
}

