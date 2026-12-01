/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class SwitchSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final int switchBack = this.getConfigInt("switch-back", 0);

    public SwitchSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity player, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(player, power);
            if (target == null) {
                return this.noTarget(player);
            }
            this.playSpellEffects((Entity)player, (Entity)target.getTarget());
            this.switchPlaces(player, target.getTarget());
            this.sendMessages(player, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.switchPlaces(caster, target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private void switchPlaces(LivingEntity player, LivingEntity target) {
        Location targetLoc = target.getLocation();
        Location casterLoc = player.getLocation();
        player.teleport(targetLoc);
        target.teleport(casterLoc);
        if (this.switchBack <= 0) {
            return;
        }
        MagicSpells.scheduleDelayedTask(() -> {
            if (player.isDead() || target.isDead()) {
                return;
            }
            Location targetLoc1 = target.getLocation();
            Location casterLoc1 = player.getLocation();
            player.teleport(targetLoc1);
            target.teleport(casterLoc1);
        }, this.switchBack);
    }
}

