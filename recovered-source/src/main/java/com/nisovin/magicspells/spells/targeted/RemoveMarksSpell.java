/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.spells.instant.MarkSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.MagicLocation;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class RemoveMarksSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final float radius = this.getConfigFloat("radius", 10.0f);
    private final boolean pointBlank = this.getConfigBoolean("point-blank", false);
    private MarkSpell markSpell;
    private final String markSpellName = this.getConfigString("mark-spell", "");

    public RemoveMarksSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        Spell spell = MagicSpells.getSpellByInternalName(this.markSpellName);
        if (spell instanceof MarkSpell) {
            this.markSpell = (MarkSpell)spell;
            return;
        }
        MagicSpells.error("RemoveMarksSpell '" + this.internalName + "' has an invalid mark-spell defined!");
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Location loc = null;
            if (this.pointBlank) {
                loc = livingEntity.getLocation();
            } else {
                Block b = this.getTargetedBlock(livingEntity, power);
                if (b != null && !BlockUtils.isAir(b.getType())) {
                    loc = b.getLocation();
                }
            }
            if (loc == null) {
                return this.noTarget(livingEntity);
            }
            this.removeMarks(livingEntity, loc, power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.removeMarks(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        this.removeMarks(null, target, power);
        return true;
    }

    private void removeMarks(LivingEntity caster, Location loc, float power) {
        float rad = this.radius * power;
        float radSq = rad * rad;
        Map<UUID, MagicLocation> marks = this.markSpell.getMarks();
        Iterator<UUID> iter = marks.keySet().iterator();
        World locWorld = loc.getWorld();
        while (iter.hasNext()) {
            MagicLocation l = marks.get(iter.next());
            if (!l.getWorld().equals(locWorld.getName()) || !(l.getLocation().distanceSquared(loc) < (double)radSq)) continue;
            iter.remove();
        }
        this.markSpell.setMarks(marks);
        this.playSpellEffects(EffectPosition.TARGET, loc);
        if (caster != null) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        }
    }
}

