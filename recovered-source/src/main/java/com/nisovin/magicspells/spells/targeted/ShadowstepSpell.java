/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class ShadowstepSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final float yaw = this.getConfigFloat("yaw", 0.0f);
    private final float pitch = this.getConfigFloat("pitch", 0.0f);
    private final double distance = this.getConfigDouble("distance", -1.0);
    private final Vector relativeOffset = this.getConfigVector("relative-offset", "-1,0,0");
    private final String strNoLandingSpot = this.getConfigString("str-no-landing-spot", "Cannot shadowstep there.");

    public ShadowstepSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.distance != -1.0) {
            this.relativeOffset.setX(this.distance);
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            boolean done = this.shadowstep(livingEntity, target.getTarget());
            if (!done) {
                return this.noTarget(livingEntity, this.strNoLandingSpot);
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
        return this.shadowstep(caster, target);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private boolean shadowstep(LivingEntity caster, LivingEntity target) {
        Location targetLoc = target.getLocation().clone();
        targetLoc.setPitch(0.0f);
        Vector startDir = targetLoc.getDirection().setY(0).normalize();
        Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
        targetLoc.add(horizOffset.multiply(this.relativeOffset.getZ())).getBlock().getLocation();
        targetLoc.add(targetLoc.getDirection().setY(0).multiply(this.relativeOffset.getX()));
        targetLoc.setY(targetLoc.getY() + this.relativeOffset.getY());
        targetLoc.setPitch(this.pitch);
        targetLoc.setYaw(targetLoc.getYaw() + this.yaw);
        Block b = targetLoc.getBlock();
        if (!BlockUtils.isPathable(b.getType()) || !BlockUtils.isPathable(b.getRelative(BlockFace.UP))) {
            return false;
        }
        this.playSpellEffects(caster.getLocation(), targetLoc);
        caster.teleport(targetLoc);
        return true;
    }
}

