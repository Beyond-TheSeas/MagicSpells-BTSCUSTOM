/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class VariableCastSpell
extends InstantSpell {
    private final String variableName = this.getConfigString("variable-name", null);
    private final String strDoesntContainSpell = this.getConfigString("str-doesnt-contain-spell", "You do not have a valid spell in memory");

    public VariableCastSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initializeVariables() {
        super.initializeVariables();
        if (MagicSpells.getVariableManager().getVariable(this.variableName) == null) {
            MagicSpells.error("VariableCastSpell '" + this.internalName + "' has an invalid variable-name defined!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            if (this.variableName == null) {
                return Spell.PostCastAction.HANDLE_NORMALLY;
            }
            String value = MagicSpells.getVariableManager().getVariable(this.variableName).getStringValue(player);
            Spell toCast = MagicSpells.getSpellByInternalName(value);
            if (toCast == null) {
                this.sendMessage((LivingEntity)player, this.strDoesntContainSpell);
                return Spell.PostCastAction.NO_MESSAGES;
            }
            toCast.cast((LivingEntity)player, power, args2);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

