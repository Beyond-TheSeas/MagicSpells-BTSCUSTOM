/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.MagicLocation;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public class LocationSpell
extends InstantSpell {
    private MagicLocation location;
    private Subspell spellToCast;
    private final String spellToCastName;

    public LocationSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String s = this.getConfigString("location", "world,0,0,0");
        try {
            String[] split = s.split(",");
            String world = split[0];
            double x = Double.parseDouble(split[1]);
            double y = Double.parseDouble(split[2]);
            double z = Double.parseDouble(split[3]);
            float yaw = 0.0f;
            float pitch = 0.0f;
            if (split.length > 4) {
                yaw = Float.parseFloat(split[4]);
            }
            if (split.length > 5) {
                pitch = Float.parseFloat(split[5]);
            }
            this.location = new MagicLocation(world, x, y, z, yaw, pitch);
        }
        catch (Exception e) {
            MagicSpells.error("LocationSpell '" + spellName + "' has an invalid location defined!");
        }
        this.spellToCastName = this.getConfigString("spell", "");
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellToCast = new Subspell(this.spellToCastName);
        if (!this.spellToCast.process() || !this.spellToCast.isTargetedLocationSpell()) {
            MagicSpells.error("LocationSpell '" + this.internalName + "' has an invalid spell defined!");
            this.spellToCast = null;
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Location loc = this.location.getLocation();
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
}

