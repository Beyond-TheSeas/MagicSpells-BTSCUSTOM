/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 */
package catt.snoop.magicspell112.worldguard;

import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.SpellFilter;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public abstract class NoMagicZone
implements Comparable<NoMagicZone> {
    private String id;
    private String message;
    private int priority;
    private boolean allowAll;
    private boolean disallowAll;
    private SpellFilter spellFilter;

    public final void create(String id, ConfigurationSection config) {
        this.id = id;
        this.message = config.getString("message", "You are in a no-magic zone.");
        this.priority = config.getInt("priority", 0);
        this.allowAll = config.getBoolean("allow-all", false);
        this.disallowAll = config.getBoolean("disallow-all", true);
        List allowedSpells = config.getStringList("allowed-spells");
        List disallowedSpells = config.getStringList("disallowed-spells");
        List allowedSpellTags = config.getStringList("allowed-spell-tags");
        List disallowedSpellTags = config.getStringList("disallowed-spell-tags");
        this.spellFilter = new SpellFilter(allowedSpells, disallowedSpells, allowedSpellTags, disallowedSpellTags);
        this.initialize(config);
    }

    public abstract void initialize(ConfigurationSection var1);

    public final ZoneCheckResult check(Player player, Spell spell) {
        return this.check(player.getLocation(), spell);
    }

    public final ZoneCheckResult check(Location location, Spell spell) {
        if (!this.inZone(location)) {
            return ZoneCheckResult.IGNORED;
        }
        if (this.disallowAll) {
            return ZoneCheckResult.DENY;
        }
        if (this.allowAll) {
            return ZoneCheckResult.ALLOW;
        }
        if (!this.spellFilter.check(spell)) {
            return ZoneCheckResult.DENY;
        }
        if (this.spellFilter.check(spell)) {
            return ZoneCheckResult.ALLOW;
        }
        return ZoneCheckResult.IGNORED;
    }

    public abstract boolean inZone(Location var1);

    public String getId() {
        return this.id;
    }

    public String getMessage() {
        return this.message;
    }

    @Override
    public int compareTo(NoMagicZone other) {
        if (this.priority < other.priority) {
            return 1;
        }
        if (this.priority > other.priority) {
            return -1;
        }
        return this.id.compareTo(other.id);
    }

    public static enum ZoneCheckResult {
        ALLOW,
        DENY,
        IGNORED;

    }
}

