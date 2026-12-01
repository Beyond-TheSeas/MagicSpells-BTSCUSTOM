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

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.Vector;

public class OffsetLocationSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final Vector relativeOffset = this.getConfigVector("relative-offset", "0,0,0");
    private final Vector absoluteOffset = this.getConfigVector("absolute-offset", "0,0,0");
    private Subspell spellToCast;
    private final String spellToCastName = this.getConfigString("spell", "");

    public OffsetLocationSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellToCast = new Subspell(this.spellToCastName);
        if (!this.spellToCast.process() || !this.spellToCast.isTargetedLocationSpell()) {
            MagicSpells.error("OffsetLocationSpell '" + this.internalName + "' has an invalid spell defined!");
            this.spellToCast = null;
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> entityTargetInfo = this.getTargetedEntity(livingEntity, power);
            Location baseTargetLocation = entityTargetInfo != null && entityTargetInfo.getTarget() != null ? entityTargetInfo.getTarget().getLocation() : this.getTargetedBlock(livingEntity, power).getLocation();
            if (baseTargetLocation == null) {
                return this.noTarget(livingEntity);
            }
            Location loc = Util.applyOffsets(baseTargetLocation, this.relativeOffset, this.absoluteOffset);
            if (loc == null) {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.spellToCast != null) {
                this.spellToCast.castAtLocation(livingEntity, loc, power);
            }
            this.playSpellEffects((Entity)livingEntity, loc);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (this.spellToCast != null) {
            this.spellToCast.castAtLocation(caster, Util.applyOffsets(target, this.relativeOffset, this.absoluteOffset), power);
        }
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.castAtLocation(null, target, power);
    }
}

