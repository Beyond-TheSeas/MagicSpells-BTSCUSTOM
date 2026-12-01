/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.BlockIterator
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.compat.EventUtil;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.BlockIterator;

public class BlinkSpell
extends TargetedSpell
implements TargetedLocationSpell {
    private final String strCantBlink = this.getConfigString("str-cant-blink", "You can't blink there.");
    private final boolean passThroughCeiling = this.getConfigBoolean("pass-through-ceiling", false);

    public BlinkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            BlockIterator iter;
            int range = this.getRange(power);
            if (range <= 0) {
                range = 25;
            }
            if (range > 125) {
                range = 125;
            }
            try {
                iter = new BlockIterator(livingEntity, range > 0 && range <= 125 ? range : 125);
            }
            catch (IllegalStateException e) {
                iter = null;
            }
            Block prev = null;
            Block found = null;
            if (iter != null) {
                while (iter.hasNext()) {
                    Block b = iter.next();
                    if (BlockUtils.isTransparent(this, b)) {
                        prev = b;
                        continue;
                    }
                    found = b;
                    break;
                }
            }
            if (found == null) {
                return this.noTarget(livingEntity, this.strCantBlink);
            }
            Object loc = null;
            if (!this.passThroughCeiling && found.getRelative(0, -1, 0).equals(prev)) {
                if (BlockUtils.isPathable(prev) && BlockUtils.isPathable(prev.getRelative(0, -1, 0))) {
                    loc = prev.getRelative(0, -1, 0).getLocation();
                }
            } else if (BlockUtils.isPathable(found.getRelative(0, 1, 0)) && BlockUtils.isPathable(found.getRelative(0, 2, 0))) {
                loc = found.getLocation();
                loc.setY(loc.getY() + 1.0);
            } else if (prev != null && BlockUtils.isPathable(prev) && BlockUtils.isPathable(prev.getRelative(0, 1, 0))) {
                loc = prev.getLocation();
            }
            if (loc != null) {
                SpellTargetLocationEvent event = new SpellTargetLocationEvent(this, livingEntity, (Location)loc, power);
                EventUtil.call(event);
                loc = event.isCancelled() ? null : event.getTargetLocation();
            }
            if (loc == null) {
                return this.noTarget(livingEntity, this.strCantBlink);
            }
            loc.setX(loc.getX() + 0.5);
            loc.setZ(loc.getZ() + 0.5);
            loc.setPitch(livingEntity.getLocation().getPitch());
            loc.setYaw(livingEntity.getLocation().getYaw());
            this.playSpellEffects((Entity)livingEntity, (Location)loc);
            livingEntity.teleport(loc);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        Location location = target.clone();
        location.setYaw(caster.getLocation().getYaw());
        location.setPitch(caster.getLocation().getPitch());
        this.playSpellEffects((Entity)caster, location);
        caster.teleport(location);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }
}

