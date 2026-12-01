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
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class RotateSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedLocationSpell {
    private final int rotationYaw = this.getConfigInt("rotation-yaw", 10);
    private final int rotationPitch = this.getConfigInt("rotation-pitch", 0);
    private final boolean random = this.getConfigBoolean("random", false);
    private final boolean affectPitch = this.getConfigBoolean("affect-pitch", false);
    private final boolean mimicDirection = this.getConfigBoolean("mimic-direction", false);
    private final String face = this.getConfigString("face", "");

    public RotateSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.spin(livingEntity, target.getTarget());
            this.playSpellEffects((Entity)livingEntity, (Entity)target.getTarget());
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.playSpellEffects((Entity)caster, (Entity)target);
        this.spin(caster, target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        this.spin(target);
        return true;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.playSpellEffects(EffectPosition.TARGET, target);
        this.spin(caster, target);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    private void spin(LivingEntity target) {
        Location loc = target.getLocation();
        if (this.random) {
            loc.setYaw((float)Util.getRandomInt(360));
            if (this.affectPitch) {
                loc.setPitch((float)(Util.getRandomInt(180) - 90));
            }
        } else {
            loc.setYaw(loc.getYaw() + (float)this.rotationYaw);
            if (this.affectPitch) {
                loc.setPitch(loc.getPitch() + (float)this.rotationPitch);
            }
        }
        target.teleport(loc);
    }

    private void spin(LivingEntity caster, LivingEntity target) {
        Location targetLoc = target.getLocation();
        Location casterLoc = caster.getLocation();
        if (this.face.isEmpty()) {
            this.spin(target);
            return;
        }
        switch (this.face) {
            case "target": {
                caster.teleport(this.changeDirection(casterLoc, targetLoc));
                break;
            }
            case "caster": {
                target.teleport(this.changeDirection(targetLoc, casterLoc));
                break;
            }
            case "away-from-caster": {
                Location loc = this.changeDirection(targetLoc, casterLoc);
                loc.setYaw(loc.getYaw() + 180.0f);
                target.teleport(loc);
                break;
            }
            case "away-from-target": {
                Location loc = this.changeDirection(casterLoc, targetLoc);
                loc.setYaw(loc.getYaw() + 180.0f);
                caster.teleport(loc);
            }
        }
    }

    private void spin(LivingEntity entity, Location target) {
        entity.teleport(this.changeDirection(entity.getLocation(), target));
    }

    private Location changeDirection(Location pos1, Location pos2) {
        Location loc = pos1.clone();
        if (this.mimicDirection) {
            if (this.affectPitch) {
                loc.setPitch(pos2.getPitch());
            }
            loc.setYaw(pos2.getYaw());
        } else {
            loc.setDirection(this.getVectorDir(pos1, pos2));
        }
        return loc;
    }

    private Vector getVectorDir(Location caster, Location target) {
        return target.clone().subtract(caster.toVector()).toVector();
    }
}

