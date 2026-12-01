/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Ageable
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.LivingEntity;

public class AgeSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final int rawAge = this.getConfigInt("age", 0);
    private final boolean setMaturity = this.getConfigBoolean("set-maturity", true);
    private final boolean applyAgeLock = this.getConfigBoolean("apply-age-lock", false);

    public AgeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetEntityInfo = this.getTargetedEntity(livingEntity, power);
            if (targetEntityInfo == null || targetEntityInfo.getTarget() == null) {
                return this.noTarget(livingEntity);
            }
            if (!(targetEntityInfo.getTarget() instanceof Ageable)) {
                return this.noTarget(livingEntity);
            }
            Ageable a = (Ageable)targetEntityInfo.getTarget();
            this.applyAgeChanges(a);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!(target instanceof Ageable)) {
            return false;
        }
        this.applyAgeChanges((Ageable)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return this.castAtEntity(null, target, power);
    }

    private void applyAgeChanges(Ageable a) {
        if (this.setMaturity) {
            a.setAge(this.rawAge);
        }
        if (this.applyAgeLock) {
            a.setAgeLock(true);
        }
    }
}

