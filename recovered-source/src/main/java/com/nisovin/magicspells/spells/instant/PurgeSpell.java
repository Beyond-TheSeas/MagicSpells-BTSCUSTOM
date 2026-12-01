/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class PurgeSpell
extends InstantSpell
implements TargetedLocationSpell {
    private double radius = this.getConfigDouble("radius", 15.0);
    private List<EntityType> entities;

    public PurgeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> list;
        if (this.radius > (double)MagicSpells.getGlobalRadius()) {
            this.radius = MagicSpells.getGlobalRadius();
        }
        if ((list = this.getConfigStringList("entities", null)) != null && !list.isEmpty()) {
            this.entities = new ArrayList<EntityType>();
            for (String s : list) {
                EntityType t = Util.getEntityType(s);
                if (t != null) {
                    this.entities.add(t);
                    continue;
                }
                MagicSpells.error("PurgeSpell '" + this.internalName + "' has an invalid entity defined: " + s);
            }
            if (this.entities.isEmpty()) {
                this.entities = null;
            }
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            boolean killed = this.purge(livingEntity.getLocation(), power);
            if (killed) {
                this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
            } else {
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        boolean killed = this.purge(target, power);
        if (killed) {
            this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        }
        return killed;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.castAtLocation(null, target, power);
    }

    private boolean purge(Location loc, float power) {
        double castingRange = this.radius * (double)power;
        Collection entitiesNearby = loc.getWorld().getNearbyEntities(loc, castingRange, castingRange, castingRange);
        boolean killed = false;
        for (Entity entity : entitiesNearby) {
            if (!(entity instanceof LivingEntity) || entity instanceof Player || this.entities != null && !this.entities.contains(entity.getType())) continue;
            this.playSpellEffectsTrail(loc, entity.getLocation());
            this.playSpellEffects(EffectPosition.TARGET, entity);
            ((LivingEntity)entity).setHealth(0.0);
            killed = true;
        }
        return killed;
    }
}

