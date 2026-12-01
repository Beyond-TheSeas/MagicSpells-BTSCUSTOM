/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetBooleanState;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class FlySpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final TargetBooleanState targetBooleanState = TargetBooleanState.getFromName(this.getConfigString("target-state", "toggle"));

    public FlySpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<Player> targetInfo = this.getTargetedPlayer(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            Player target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            boolean flying = this.targetBooleanState.getBooleanState(target.isFlying());
            target.setAllowFlight(flying);
            target.setFlying(flying);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!(target instanceof Player)) {
            return false;
        }
        boolean flying = this.targetBooleanState.getBooleanState(((Player)target).isFlying());
        ((Player)target).setAllowFlight(flying);
        ((Player)target).setFlying(flying);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!(target instanceof Player)) {
            return false;
        }
        boolean flying = this.targetBooleanState.getBooleanState(((Player)target).isFlying());
        ((Player)target).setAllowFlight(flying);
        ((Player)target).setFlying(flying);
        return true;
    }
}

