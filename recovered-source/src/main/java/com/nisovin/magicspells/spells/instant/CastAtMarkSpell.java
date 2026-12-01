/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.instant.MarkSpell;
import com.nisovin.magicspells.util.MagicConfig;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class CastAtMarkSpell
extends InstantSpell {
    private final String strNoMark = this.getConfigString("str-no-mark", "You do not have a mark specified");
    private final String markSpellName = this.getConfigString("mark-spell", "");
    private final String spellToCastName = this.getConfigString("spell", "");
    private MarkSpell markSpell;
    private Subspell spellToCast;
    private boolean initialized = false;

    public CastAtMarkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.initialized) {
            return;
        }
        Spell spell = MagicSpells.getSpellByInternalName(this.markSpellName);
        if (spell == null || !(spell instanceof MarkSpell)) {
            MagicSpells.error("CastAtMarkSpell '" + this.internalName + "' has an invalid mark-spell defined!");
            return;
        }
        this.markSpell = (MarkSpell)spell;
        this.spellToCast = new Subspell(this.spellToCastName);
        if (!this.spellToCast.process() || !this.spellToCast.isTargetedLocationSpell()) {
            MagicSpells.error("CastAtMarkSpell '" + this.internalName + "' has an invalid spell defined!");
            return;
        }
        this.initialized = true;
    }

    @Override
    public void turnOff() {
        super.turnOff();
        this.markSpell = null;
        this.spellToCast = null;
        this.initialized = false;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (!this.initialized) {
            return Spell.PostCastAction.HANDLE_NORMALLY;
        }
        if (state == Spell.SpellCastState.NORMAL) {
            Location effectiveMark = this.markSpell.getEffectiveMark(livingEntity);
            if (effectiveMark == null) {
                this.sendMessage(livingEntity, this.strNoMark);
                return Spell.PostCastAction.HANDLE_NORMALLY;
            }
            this.spellToCast.castAtLocation(livingEntity, effectiveMark, power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

