/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Vehicle
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.RegexUtil;
import io.papermc.lib.PaperLib;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Vehicle;

public class GateSpell
extends InstantSpell {
    private static final Pattern COORDINATE_PATTERN = Pattern.compile("^-?[0-9]+,[0-9]+,-?[0-9]+(,-?[0-9.]+,-?[0-9.]+)?$");
    private final String world = this.getConfigString("world", "CURRENT");
    private String coords = this.getConfigString("coordinates", "SPAWN");
    private final String strGateFailed = this.getConfigString("str-gate-failed", "Unable to teleport.");

    public GateSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            boolean canTeleport;
            World effectiveWorld = this.world.equals("CURRENT") ? livingEntity.getWorld() : (this.world.equals("DEFAULT") ? (World)Bukkit.getServer().getWorlds().get(0) : Bukkit.getServer().getWorld(this.world));
            if (effectiveWorld == null) {
                MagicSpells.error("GateSpell '" + this.internalName + "' has a non existent world defined!");
                this.sendMessage(this.strGateFailed, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Location location = null;
            this.coords = this.coords.replace(" ", "");
            if (RegexUtil.matches(COORDINATE_PATTERN, this.coords)) {
                Object c = this.coords.split(",");
                int x = Integer.parseInt(c[0]);
                int y = Integer.parseInt((String)c[1]);
                int z = Integer.parseInt((String)c[2]);
                float yaw = 0.0f;
                float pitch = 0.0f;
                if (((Object)c).length > 3) {
                    yaw = Float.parseFloat((String)c[3]);
                    pitch = Float.parseFloat((String)c[4]);
                }
                location = new Location(effectiveWorld, (double)x, (double)y, (double)z, yaw, pitch);
            }
            if (location == null) {
                switch (this.coords.toUpperCase()) {
                    case "SPAWN": {
                        location = effectiveWorld.getSpawnLocation();
                        location = new Location(effectiveWorld, location.getX(), (double)(effectiveWorld.getHighestBlockYAt(location) + 1), location.getZ());
                        break;
                    }
                    case "EXACTSPAWN": {
                        location = effectiveWorld.getSpawnLocation();
                        break;
                    }
                    case "CURRENT": {
                        Location l = livingEntity.getLocation();
                        location = new Location(effectiveWorld, (double)l.getBlockX(), (double)l.getBlockY(), (double)l.getBlockZ(), l.getYaw(), l.getPitch());
                        break;
                    }
                    default: {
                        MagicSpells.error("GateSpell '" + this.internalName + "' has invalid coordinates defined!");
                        this.sendMessage(this.strGateFailed, livingEntity, args2);
                        return Spell.PostCastAction.ALREADY_HANDLED;
                    }
                }
            }
            location.setX(location.getX() + 0.5);
            location.setZ(location.getZ() + 0.5);
            MagicSpells.debug(3, "Gate location: " + location);
            Block b = location.getBlock();
            if (!BlockUtils.isPathable(b) || !BlockUtils.isPathable(b.getRelative(0, 1, 0))) {
                MagicSpells.error("GateSpell '" + this.internalName + "' has landing spot blocked!");
                this.sendMessage(this.strGateFailed, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Location from = livingEntity.getLocation();
            Location to = b.getLocation();
            boolean bl = canTeleport = !(livingEntity instanceof Vehicle) && !livingEntity.isDead();
            if (!canTeleport) {
                MagicSpells.error("GateSpell '" + this.internalName + "': teleport prevented!");
                this.sendMessage(this.strGateFailed, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            PaperLib.teleportAsync((Entity)livingEntity, location);
            this.playSpellEffects(EffectPosition.CASTER, from);
            this.playSpellEffects(EffectPosition.TARGET, to);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }
}

