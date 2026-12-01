/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.LivingEntity;

public class HoldRightSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedLocationSpell {
    private final int resetTime = this.getConfigInt("reset-time", 250);
    private final float maxDuration = this.getConfigFloat("max-duration", 0.0f);
    private final float maxDistance = this.getConfigFloat("max-distance", 0.0f);
    private final boolean targetEntity = this.getConfigBoolean("target-entity", true);
    private final boolean targetLocation = this.getConfigBoolean("target-location", false);
    private Subspell spellToCast;
    private final String spellToCastName = this.getConfigString("spell", "");
    private final Map<UUID, CastData> casting = new HashMap<UUID, CastData>();

    public HoldRightSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellToCast = new Subspell(this.spellToCastName);
        if (!this.spellToCast.process()) {
            this.spellToCast = null;
            MagicSpells.error("HoldRightSpell '" + this.internalName + "' has an invalid spell defined!");
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state != Spell.SpellCastState.NORMAL) return Spell.PostCastAction.HANDLE_NORMALLY;
        CastData data = this.casting.get(livingEntity.getUniqueId());
        if (data != null && data.isValid(livingEntity)) {
            data.cast(livingEntity);
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        if (this.targetEntity) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) return this.noTarget(livingEntity);
            data = new CastData(target.getTarget(), target.getPower());
        } else if (this.targetLocation) {
            Block block = this.getTargetedBlock(livingEntity, power);
            if (block == null || block.getType() == Material.AIR) return this.noTarget(livingEntity);
            data = new CastData(block.getLocation().add(0.5, 0.5, 0.5), power);
        } else {
            data = new CastData(power);
        }
        if (data == null) return Spell.PostCastAction.HANDLE_NORMALLY;
        data.cast(livingEntity);
        this.casting.put(livingEntity.getUniqueId(), data);
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (!this.targetLocation) {
            return false;
        }
        CastData data = this.casting.get(caster.getUniqueId());
        if (data != null && data.isValid(caster)) {
            data.cast(caster);
            return true;
        }
        data = new CastData(target, power);
        data.cast(caster);
        this.casting.put(caster.getUniqueId(), data);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.targetEntity) {
            return false;
        }
        CastData data = this.casting.get(caster.getUniqueId());
        if (data != null && data.isValid(caster)) {
            data.cast(caster);
            return true;
        }
        data = new CastData(target, power);
        data.cast(caster);
        this.casting.put(caster.getUniqueId(), data);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private class CastData {
        private Location targetLocation = null;
        private LivingEntity targetEntity = null;
        private final float power;
        private final long start = System.currentTimeMillis();
        private long lastCast = 0L;

        private CastData(LivingEntity target, float power) {
            this.targetEntity = target;
            this.power = power;
        }

        private CastData(Location target, float power) {
            this.targetLocation = target;
            this.power = power;
        }

        private CastData(float power) {
            this.power = power;
        }

        private boolean isValid(LivingEntity livingEntity) {
            if (this.lastCast < System.currentTimeMillis() - (long)HoldRightSpell.this.resetTime) {
                return false;
            }
            if (HoldRightSpell.this.maxDuration > 0.0f && (float)(System.currentTimeMillis() - this.start) > HoldRightSpell.this.maxDuration * 1000.0f) {
                return false;
            }
            if (HoldRightSpell.this.maxDistance > 0.0f) {
                Location l = this.targetLocation;
                if (this.targetEntity != null) {
                    l = this.targetEntity.getLocation();
                }
                if (l == null) {
                    return false;
                }
                if (!l.getWorld().equals(livingEntity.getWorld())) {
                    return false;
                }
                return !(l.distanceSquared(livingEntity.getLocation()) > (double)(HoldRightSpell.this.maxDistance * HoldRightSpell.this.maxDistance));
            }
            return true;
        }

        private void cast(LivingEntity caster) {
            this.lastCast = System.currentTimeMillis();
            if (this.targetEntity != null) {
                HoldRightSpell.this.spellToCast.castAtEntity(caster, this.targetEntity, this.power);
            } else if (this.targetLocation != null) {
                HoldRightSpell.this.spellToCast.castAtLocation(caster, this.targetLocation, this.power);
            } else {
                HoldRightSpell.this.spellToCast.cast(caster, this.power);
            }
        }
    }
}

