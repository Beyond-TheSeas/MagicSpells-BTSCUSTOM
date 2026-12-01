/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.MagicConfig;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class TimeSpell
extends InstantSpell
implements TargetedLocationSpell {
    private final int timeToSet = this.getConfigInt("time-to-set", 0);
    private final String strAnnounce = this.getConfigString("str-announce", "The sun suddenly appears in the sky.");

    public TimeSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            World world = livingEntity.getWorld();
            this.setTime(world);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.setTime(target.getWorld());
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        this.setTime(target.getWorld());
        return true;
    }

    private void setTime(World world) {
        world.setTime((long)this.timeToSet);
        for (Player p : world.getPlayers()) {
            this.sendMessage(this.strAnnounce, (LivingEntity)p, MagicSpells.NULL_ARGS);
        }
    }
}

