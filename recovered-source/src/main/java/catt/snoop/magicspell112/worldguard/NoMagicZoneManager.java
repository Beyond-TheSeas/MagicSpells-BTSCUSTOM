/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package catt.snoop.magicspell112.worldguard;

import catt.snoop.magicspell112.conditions.NoMagicZoneWorldGuard;
import catt.snoop.magicspell112.worldguard.NoMagicZone;
import catt.snoop.magicspell112.worldguard.NoMagicZoneCuboid;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class NoMagicZoneManager {
    private Map<String, Class<? extends NoMagicZone>> zoneTypes = new HashMap<String, Class<? extends NoMagicZone>>();
    private Map<String, NoMagicZone> zones;
    private Set<NoMagicZone> zonesOrdered;

    public NoMagicZoneManager() {
        this.zoneTypes.put("cuboid", NoMagicZoneCuboid.class);
        this.zoneTypes.put("worldguard", NoMagicZoneWorldGuard.class);
    }

    public void load(MagicConfig config) {
        this.zones = new HashMap<String, NoMagicZone>();
        this.zonesOrdered = new TreeSet<NoMagicZone>();
        Set<String> zoneNodes = config.getKeys("no-magic-zones");
        if (zoneNodes != null) {
            for (String node : zoneNodes) {
                NoMagicZone zone;
                ConfigurationSection zoneConfig = config.getSection("no-magic-zones." + node);
                if (!zoneConfig.getBoolean("enabled", true)) continue;
                String type = zoneConfig.getString("type", "");
                if (type.isEmpty()) {
                    MagicSpells.error("Invalid no-magic zone type '" + type + "' on zone '" + node + '\'');
                    continue;
                }
                Class<? extends NoMagicZone> clazz = this.zoneTypes.get(type);
                if (clazz == null) {
                    MagicSpells.error("Invalid no-magic zone type '" + type + "' on zone '" + node + '\'');
                    continue;
                }
                try {
                    zone = clazz.newInstance();
                }
                catch (Exception e) {
                    MagicSpells.error("Failed to create no-magic zone '" + node + '\'');
                    e.printStackTrace();
                    continue;
                }
                zone.create(node, zoneConfig);
                this.zones.put(node, zone);
                this.zonesOrdered.add(zone);
                MagicSpells.debug(3, "Loaded no-magic zone: " + node);
            }
        }
        MagicSpells.debug(1, "No-magic zones loaded: " + this.zones.size());
    }

    public boolean willFizzle(LivingEntity livingEntity, Spell spell) {
        return this.willFizzle(livingEntity.getLocation(), spell);
    }

    public boolean willFizzle(Location location, Spell spell) {
        if (this.zonesOrdered == null || this.zonesOrdered.isEmpty()) {
            return false;
        }
        for (NoMagicZone zone : this.zonesOrdered) {
            if (zone == null) {
                return false;
            }
            NoMagicZone.ZoneCheckResult result = zone.check(location, spell);
            if (result == NoMagicZone.ZoneCheckResult.DENY) {
                return true;
            }
            if (result != NoMagicZone.ZoneCheckResult.ALLOW) continue;
            return false;
        }
        return false;
    }

    public boolean inZone(Player player, String zoneName) {
        return this.inZone(player.getLocation(), zoneName);
    }

    public boolean inZone(Location loc, String zoneName) {
        NoMagicZone zone = this.zones.get(zoneName);
        return zone != null && zone.inZone(loc);
    }

    public void sendNoMagicMessage(LivingEntity livingEntity, Spell spell) {
        for (NoMagicZone zone : this.zonesOrdered) {
            NoMagicZone.ZoneCheckResult result = zone.check(livingEntity.getLocation(), spell);
            if (result != NoMagicZone.ZoneCheckResult.DENY) continue;
            MagicSpells.sendMessage(zone.getMessage(), livingEntity, null);
            return;
        }
    }

    public int zoneCount() {
        return this.zones.size();
    }

    public Map<String, NoMagicZone> getZones() {
        return this.zones;
    }

    public void addZoneType(String name, Class<? extends NoMagicZone> clazz) {
        this.zoneTypes.put(name, clazz);
    }

    public void turnOff() {
        if (this.zoneTypes != null) {
            this.zoneTypes.clear();
        }
        if (this.zones != null) {
            this.zones.clear();
        }
        this.zoneTypes = null;
        this.zones = null;
    }
}

