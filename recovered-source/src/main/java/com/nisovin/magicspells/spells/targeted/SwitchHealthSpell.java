/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class SwitchHealthSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final boolean requireLesserHealthPercent = this.getConfigBoolean("require-lesser-health-percent", false);
    private final boolean requireGreaterHealthPercent = this.getConfigBoolean("require-greater-health-percent", false);

    public SwitchHealthSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(caster, power);
            if (target == null) {
                return this.noTarget(caster);
            }
            boolean ok = this.switchHealth(caster, target.getTarget());
            if (!ok) {
                return this.noTarget(caster);
            }
            this.sendMessages(caster, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        return this.switchHealth(caster, target);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private boolean switchHealth(LivingEntity caster, LivingEntity target) {
        if (caster.isDead() || target.isDead()) {
            return false;
        }
        double casterPct = caster.getHealth() / Util.getMaxHealth(caster);
        double targetPct = target.getHealth() / Util.getMaxHealth(target);
        if (this.requireGreaterHealthPercent && casterPct < targetPct) {
            return false;
        }
        if (this.requireLesserHealthPercent && casterPct > targetPct) {
            return false;
        }
        caster.setHealth(targetPct * Util.getMaxHealth(caster));
        target.setHealth(casterPct * Util.getMaxHealth(target));
        this.playSpellEffects((Entity)caster, (Entity)target);
        return true;
    }
}

