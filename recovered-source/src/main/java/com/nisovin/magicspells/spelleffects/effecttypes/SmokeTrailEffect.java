/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.ConfigurationSection;

public class SmokeTrailEffect
extends SpellEffect {
    private int interval;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.interval = config.getInt("interval", 0);
    }

    @Override
    public Runnable playEffect(Location location1, Location location2) {
        SmokeStreamEffect effect = new SmokeStreamEffect(location1, location2);
        if (this.interval > 0) {
            effect.start(this.interval);
        } else {
            effect.showNoAnimation();
        }
        return null;
    }

    private class SmokeStreamEffect
    implements Runnable {
        private final Location startLoc;
        private final Location endLoc;
        private final List<Location> locationsForProjection;
        private final World world;
        private int i;
        private int id;

        SmokeStreamEffect(Location loc1, Location loc2) {
            this.startLoc = loc1;
            this.endLoc = loc2;
            this.world = this.startLoc.getWorld();
            this.locationsForProjection = this.calculateLocsForProjection();
            this.i = 0;
        }

        public void start(int interval) {
            this.id = MagicSpells.scheduleRepeatingTask(this, interval, interval);
        }

        void showNoAnimation() {
            while (this.i < this.locationsForProjection.size()) {
                this.run();
            }
        }

        @Override
        public void run() {
            if (this.i > this.locationsForProjection.size() - 1) {
                MagicSpells.cancelTask(this.id);
                return;
            }
            Location loc = this.locationsForProjection.get(this.i);
            for (int j = 0; j <= 8; j += 2) {
                this.world.playEffect(loc, Effect.SMOKE, j);
            }
            ++this.i;
        }

        private List<Location> calculateLocsForProjection() {
            double x1 = this.endLoc.getX();
            double y1 = this.endLoc.getY();
            double z1 = this.endLoc.getZ();
            double x2 = this.startLoc.getX();
            double y2 = this.startLoc.getY();
            double z2 = this.startLoc.getZ();
            double xVect = x2 - x1;
            double yVect = y2 - y1;
            double zVect = z2 - z1;
            double distance = this.startLoc.distance(this.endLoc);
            ArrayList<Location> tmp = new ArrayList<Location>((int)Math.floor(distance));
            for (double t = 0.0; t <= 1.0; t += 1.0 / distance) {
                tmp.add(new Location(this.world, x2 - xVect * t, y2 - yVect * t + 1.0, z2 - zVect * t));
            }
            return tmp;
        }
    }
}

