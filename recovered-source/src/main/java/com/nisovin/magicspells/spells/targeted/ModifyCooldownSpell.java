/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class ModifyCooldownSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final SpellFilter filter;
    private final float seconds = this.getConfigFloat("seconds", 1.0f);
    private final float multiplier = this.getConfigFloat("multiplier", 0.0f);

    public ModifyCooldownSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> tagList = this.getConfigStringList("spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.modifyCooldowns(target.getTarget(), target.getPower());
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.modifyCooldowns(target, power);
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.modifyCooldowns(target, power);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    private void modifyCooldowns(LivingEntity target, float power) {
        float sec = this.seconds * power;
        float mult = this.multiplier * (1.0f / power);
        for (Spell spell : MagicSpells.spells()) {
            if (!spell.onCooldown(target) || !this.filter.check(spell)) continue;
            float cd = spell.getCooldown(target) - sec;
            if (mult > 0.0f) {
                cd *= mult;
            }
            if (cd < 0.0f) {
                cd = 0.0f;
            }
            spell.setCooldown(target, cd, false);
        }
    }
}

