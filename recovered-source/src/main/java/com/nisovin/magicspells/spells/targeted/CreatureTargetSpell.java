/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Creature
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class CreatureTargetSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private final String targetSpellName = this.getConfigString("spell", "");
    private Subspell targetSpell;

    public CreatureTargetSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.targetSpell = new Subspell(this.targetSpellName);
        if (!this.targetSpell.process()) {
            this.targetSpell = null;
            if (!this.targetSpellName.isEmpty()) {
                MagicSpells.error("CreatureTargetSpell '" + this.internalName + "' has an invalid spell defined!");
            }
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            this.castSpells(livingEntity, power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.castSpells(caster, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        this.castSpells(caster, power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        this.playSpellEffects(from, (Entity)target);
        return true;
    }

    private void castSpells(LivingEntity livingEntity, float power) {
        if (!(livingEntity instanceof Creature)) {
            return;
        }
        Creature caster = (Creature)livingEntity;
        LivingEntity target = caster.getTarget();
        if (target == null || !target.isValid()) {
            return;
        }
        this.playSpellEffects((Entity)caster, (Entity)target);
        if (this.targetSpell == null) {
            return;
        }
        if (this.targetSpell.isTargetedEntityFromLocationSpell()) {
            this.targetSpell.castAtEntityFromLocation((LivingEntity)caster, caster.getLocation(), target, power);
        } else if (this.targetSpell.isTargetedLocationSpell()) {
            this.targetSpell.castAtLocation((LivingEntity)caster, target.getLocation(), power);
        } else if (this.targetSpell.isTargetedEntitySpell()) {
            this.targetSpell.castAtEntity((LivingEntity)caster, target, power);
        }
    }
}

