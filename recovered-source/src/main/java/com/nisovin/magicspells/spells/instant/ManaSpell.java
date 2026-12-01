/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.instant;

import catt.snoop.magicspell112.mana.ManaChangeReason;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class ManaSpell
extends InstantSpell {
    private final int mana = this.getConfigInt("mana", 25);

    public ManaSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            int amount = Math.round((float)this.mana * power);
            boolean added = MagicSpells.getManaHandler().addMana(player, amount, ManaChangeReason.OTHER);
            if (!added) {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

