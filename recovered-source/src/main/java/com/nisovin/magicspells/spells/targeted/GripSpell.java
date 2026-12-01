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
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class GripSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private final float yOffset = this.getConfigFloat("y-offset", 0.0f);
    private final float locationOffset = this.getConfigFloat("location-offset", 0.0f);
    private final boolean checkGround = this.getConfigBoolean("check-ground", true);
    private final Vector relativeOffset = this.getConfigVector("relative-offset", "1,1,0");
    private final String strCantGrip = this.getConfigString("str-cant-grip", "");

    public GripSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.locationOffset != 0.0f) {
            this.relativeOffset.setX(this.locationOffset);
        }
        if (this.yOffset != 0.0f) {
            this.relativeOffset.setY(this.yOffset);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            if (!this.grip(livingEntity.getLocation(), target.getTarget())) {
                return this.noTarget(livingEntity, this.strCantGrip);
            }
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        return this.grip(caster.getLocation(), target);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        return this.grip(from, target);
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        return this.grip(from, target);
    }

    private boolean grip(Location from, LivingEntity target) {
        Location loc = from.clone();
        Vector startDir = loc.clone().getDirection().normalize();
        Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
        loc.add(horizOffset.multiply(this.relativeOffset.getZ())).getBlock().getLocation();
        loc.add(loc.getDirection().clone().multiply(this.relativeOffset.getX()));
        loc.setY(loc.getY() + this.relativeOffset.getY());
        if (this.checkGround && !BlockUtils.isPathable(loc.getBlock())) {
            return false;
        }
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        this.playSpellEffectsTrail(from, loc);
        return target.teleport(loc);
    }
}

