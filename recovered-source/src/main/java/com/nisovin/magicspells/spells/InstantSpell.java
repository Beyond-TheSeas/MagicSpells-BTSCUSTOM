/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.MagicConfig;

public abstract class InstantSpell
extends Spell {
    private final boolean castWithItem = this.getConfigBoolean("can-cast-with-item", true);
    private final boolean castByCommand = this.getConfigBoolean("can-cast-by-command", true);

    public InstantSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public boolean canCastWithItem() {
        return this.castWithItem;
    }

    @Override
    public boolean canCastByCommand() {
        return !this.castByCommand;
    }
}

