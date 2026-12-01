/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Slime
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetChecker;
import com.nisovin.magicspells.util.VariableMod;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Slime;

public class SlimeSizeSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private VariableMod variableMod;
    private final String size = this.getConfigString("size", "=5");
    private int minSize = this.getConfigInt("min-size", 0);
    private int maxSize = this.getConfigInt("max-size", 20);
    private static final ValidTargetChecker isSlimeChecker = entity -> entity instanceof Slime;

    public SlimeSizeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.minSize < 0) {
            this.minSize = 0;
        }
        if (this.maxSize < this.minSize) {
            this.maxSize = this.minSize;
        }
    }

    @Override
    public void initializeVariables() {
        super.initializeVariables();
        this.variableMod = new VariableMod(this.size);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            LivingEntity targetEntity = targetInfo.getTarget();
            this.setSize(livingEntity, targetEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.setSize(caster, target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.setSize(null, target);
        return true;
    }

    @Override
    public ValidTargetChecker getValidTargetChecker() {
        return isSlimeChecker;
    }

    private void setSize(LivingEntity caster, LivingEntity target) {
        if (!(target instanceof Slime)) {
            return;
        }
        if (!(caster instanceof Player)) {
            return;
        }
        Slime slime = (Slime)target;
        double rawOutputValue = this.variableMod.getValue((Player)caster, null, slime.getSize());
        int finalSize = Util.clampValue(this.minSize, this.maxSize, (int)rawOutputValue);
        slime.setSize(finalSize);
    }
}

