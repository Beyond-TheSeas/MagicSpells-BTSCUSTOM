/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class SkinSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final String texture = this.getConfigString("texture", null);
    private final String signature = this.getConfigString("signature", null);

    public SkinSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<Player> targetInfo = this.getTargetedPlayer(livingEntity, power);
            if (targetInfo == null || targetInfo.getTarget() == null) {
                return this.noTarget(livingEntity);
            }
            MagicSpells.getVolatileCodeHandler().setSkin(targetInfo.getTarget(), this.texture, this.signature);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!(target instanceof Player)) {
            return false;
        }
        MagicSpells.getVolatileCodeHandler().setSkin((Player)target, this.texture, this.signature);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!(target instanceof Player)) {
            return false;
        }
        MagicSpells.getVolatileCodeHandler().setSkin((Player)target, this.texture, this.signature);
        return true;
    }
}

