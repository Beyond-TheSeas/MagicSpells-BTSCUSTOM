/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.MagicLocation;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;

public class MarkSpell
extends InstantSpell
implements TargetedLocationSpell {
    private Map<UUID, MagicLocation> marks = new HashMap<UUID, MagicLocation>();
    private MagicLocation defaultMark = null;
    private final boolean permanentMarks = this.getConfigBoolean("permanent-marks", true);
    private final boolean enableDefaultMarks = this.getConfigBoolean("enable-default-marks", false);
    private final boolean useAsRespawnLocation = this.getConfigBoolean("use-as-respawn-location", false);

    public MarkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.enableDefaultMarks) {
            String s = this.getConfigString("default-mark", "world,0,0,0");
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
                this.defaultMark = new MagicLocation(world, x, y, z, yaw, pitch);
            }
            catch (Exception e) {
                MagicSpells.error("MarkSpell '" + this.internalName + "' has an invalid default-mark defined!");
                MagicSpells.error("Invalid default mark on MarkSpell '" + spellName + '\'');
            }
        }
        if (this.permanentMarks) {
            this.loadMarks();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            this.marks.put(this.getKey(livingEntity), new MagicLocation(livingEntity.getLocation()));
            if (this.permanentMarks) {
                this.saveMarks();
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        this.marks.put(this.getKey(caster), new MagicLocation(target));
        if (caster != null) {
            this.playSpellEffects((Entity)caster, target);
        }
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (!this.permanentMarks) {
            this.marks.remove(this.getKey((LivingEntity)event.getPlayer()));
        }
    }

    @EventHandler
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!this.useAsRespawnLocation) {
            return;
        }
        MagicLocation loc = this.marks.get(this.getKey((LivingEntity)event.getPlayer()));
        if (loc != null) {
            event.setRespawnLocation(loc.getLocation());
        } else if (this.enableDefaultMarks && this.defaultMark != null) {
            event.setRespawnLocation(this.defaultMark.getLocation());
        }
    }

    public Map<UUID, MagicLocation> getMarks() {
        return this.marks;
    }

    public void setMarks(Map<UUID, MagicLocation> newMarks) {
        this.marks = newMarks;
        if (this.permanentMarks) {
            this.saveMarks();
        }
    }

    private void loadMarks() {
        try {
            Scanner scanner = new Scanner(new File(MagicSpells.plugin.getDataFolder(), "marks-" + this.internalName + ".txt"));
            while (scanner.hasNext()) {
                String line = scanner.nextLine();
                if (line.isEmpty()) continue;
                try {
                    String[] data = line.split(":");
                    MagicLocation loc = new MagicLocation(data[1], Double.parseDouble(data[2]), Double.parseDouble(data[3]), Double.parseDouble(data[4]), Float.parseFloat(data[5]), Float.parseFloat(data[6]));
                    this.marks.put(UUID.fromString(data[0].toLowerCase()), loc);
                }
                catch (Exception e) {
                    MagicSpells.plugin.getServer().getLogger().severe("MarkSpell '" + this.internalName + "' failed to load mark:" + line);
                }
            }
            scanner.close();
        }
        catch (Exception e) {
            MagicSpells.debug("Failed to load marks file (does it exist?) " + e.getCause() + " " + e.getMessage());
        }
    }

    private void saveMarks() {
        try {
            BufferedWriter writer = new BufferedWriter(new FileWriter(new File(MagicSpells.plugin.getDataFolder(), "marks-" + this.internalName + ".txt"), false));
            for (Map.Entry<UUID, MagicLocation> stringMagicLocationEntry : this.marks.entrySet()) {
                Entity entity = Bukkit.getEntity((UUID)stringMagicLocationEntry.getKey());
                if (!(entity instanceof Player)) continue;
                MagicLocation loc = stringMagicLocationEntry.getValue();
                writer.append(stringMagicLocationEntry.getKey().toString()).append(String.valueOf(':')).append(loc.getWorld()).append(String.valueOf(':')).append(String.valueOf(loc.getX())).append(String.valueOf(':')).append(String.valueOf(loc.getY())).append(String.valueOf(':')).append(String.valueOf(loc.getZ())).append(String.valueOf(':')).append(String.valueOf(loc.getYaw())).append(String.valueOf(':')).append(String.valueOf(loc.getPitch()));
                writer.newLine();
            }
            writer.close();
        }
        catch (Exception e) {
            MagicSpells.plugin.getServer().getLogger().severe("MagicSpells: Error saving marks");
        }
    }

    public UUID getKey(LivingEntity livingEntity) {
        if (livingEntity == null) {
            return null;
        }
        return livingEntity.getUniqueId();
    }

    public boolean usesDefaultMark() {
        return this.enableDefaultMarks;
    }

    public Location getEffectiveMark(LivingEntity livingEntity) {
        MagicLocation m = this.marks.get(this.getKey(livingEntity));
        if (m == null) {
            if (this.enableDefaultMarks) {
                return this.defaultMark.getLocation();
            }
            return null;
        }
        return m.getLocation();
    }

    public Location getEffectiveMark(String player) {
        Player pl = Bukkit.getPlayer((String)player);
        if (pl == null) {
            return null;
        }
        if (!pl.isOnline()) {
            return null;
        }
        MagicLocation m = this.marks.get(pl.getUniqueId());
        if (m == null) {
            if (this.enableDefaultMarks) {
                return this.defaultMark.getLocation();
            }
            return null;
        }
        return m.getLocation();
    }
}

