/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class TeleportSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final float yaw = this.getConfigFloat("yaw", 0.0f);
    private final float pitch = this.getConfigFloat("pitch", 0.0f);
    private final Vector relativeOffset = this.getConfigVector("relative-offset", "0,0.1,0");
    private final String strCantTeleport = this.getConfigString("str-cant-teleport", "");

    public TeleportSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(caster, power);
            if (target == null) {
                return this.noTarget(caster);
            }
            if (!this.teleport(caster, target.getTarget())) {
                return this.noTarget(caster, this.strCantTeleport);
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
        return this.teleport(caster, target);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private boolean teleport(LivingEntity caster, LivingEntity target) {
        Location targetLoc = target.getLocation();
        Location startLoc = caster.getLocation();
        Vector startDir = startLoc.clone().getDirection().normalize();
        Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
        targetLoc.add(horizOffset.multiply(this.relativeOffset.getZ())).getBlock().getLocation();
        targetLoc.add(startLoc.getDirection().multiply(this.relativeOffset.getX()));
        targetLoc.setY(targetLoc.getY() + this.relativeOffset.getY());
        targetLoc.setPitch(startLoc.getPitch() - this.pitch);
        targetLoc.setYaw(startLoc.getYaw() + this.yaw);
        if (!BlockUtils.isPathable(targetLoc.getBlock())) {
            return false;
        }
        this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        this.playSpellEffectsTrail(startLoc, targetLoc);
        return caster.teleport(targetLoc);
    }
}

