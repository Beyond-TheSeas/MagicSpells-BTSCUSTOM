/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class FoodSpell
extends InstantSpell {
    private final int food = this.getConfigInt("food", 4);
    private float saturation = this.getConfigFloat("saturation", 2.5f);
    private final float maxSaturation = this.getConfigFloat("max-saturation", 0.0f);

    public FoodSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            Player player = (Player)livingEntity;
            int f = player.getFoodLevel() + this.food;
            if (f > 20) {
                f = 20;
            }
            player.setFoodLevel(f);
            float s = player.getSaturation() + this.saturation;
            if (this.maxSaturation > 0.0f && this.saturation > this.maxSaturation) {
                this.saturation = this.maxSaturation;
            }
            player.setSaturation(s);
            this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

