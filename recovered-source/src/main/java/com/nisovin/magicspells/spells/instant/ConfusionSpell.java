/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class ConfusionSpell
extends InstantSpell
implements TargetedLocationSpell {
    private double radius = this.getConfigDouble("radius", 10.0);

    public ConfusionSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.radius > (double)MagicSpells.getGlobalRadius()) {
            this.radius = MagicSpells.getGlobalRadius();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            this.confuse(livingEntity, livingEntity.getLocation(), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.confuse(caster, target, power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    private void confuse(LivingEntity caster, Location location, float power) {
        double castingRange = Math.round(this.radius * (double)power);
        Collection entities = location.getWorld().getNearbyEntities(location, castingRange, castingRange, castingRange);
        ArrayList<LivingEntity> monsters = new ArrayList<LivingEntity>();
        for (Entity e : entities) {
            if (!(e instanceof LivingEntity) || !this.validTargetList.canTarget(caster, e)) continue;
            monsters.add((LivingEntity)e);
        }
        for (int i = 0; i < monsters.size(); ++i) {
            int next = i + 1;
            if (next >= monsters.size()) {
                next = 0;
            }
            MagicSpells.getVolatileCodeHandler().setTarget((LivingEntity)monsters.get(i), (LivingEntity)monsters.get(next));
            this.playSpellEffects(EffectPosition.TARGET, (Entity)monsters.get(i));
            this.playSpellEffectsTrail(caster.getLocation(), ((LivingEntity)monsters.get(i)).getLocation());
        }
        this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
    }
}

