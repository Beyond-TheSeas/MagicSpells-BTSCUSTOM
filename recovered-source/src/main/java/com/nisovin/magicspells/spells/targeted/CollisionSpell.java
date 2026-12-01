/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetBooleanState;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.entity.LivingEntity;

public class CollisionSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final TargetBooleanState targetBooleanState = TargetBooleanState.getFromName(this.getConfigString("target-state", "toggle"));

    public CollisionSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            LivingEntity target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            target.setCollidable(this.targetBooleanState.getBooleanState(target.isCollidable()));
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        target.setCollidable(this.targetBooleanState.getBooleanState(target.isCollidable()));
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        target.setCollidable(this.targetBooleanState.getBooleanState(target.isCollidable()));
        return true;
    }
}

