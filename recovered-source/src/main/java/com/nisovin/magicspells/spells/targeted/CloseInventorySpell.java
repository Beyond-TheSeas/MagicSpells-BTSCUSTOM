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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class CloseInventorySpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final int delay = this.getConfigInt("delay", 0);

    public CloseInventorySpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            this.close(livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        return this.close(target);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return this.close(target);
    }

    private boolean close(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        Player player = (Player)livingEntity;
        if (this.delay > 0) {
            MagicSpells.scheduleDelayedTask(() -> ((Player)player).closeInventory(), this.delay);
        } else {
            player.closeInventory();
        }
        return true;
    }
}

