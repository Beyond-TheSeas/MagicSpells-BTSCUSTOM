/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Effect
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.BlockUtils;
import java.util.Random;
import org.bukkit.Effect;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.configuration.ConfigurationSection;

public class CloudEffect
extends SpellEffect {
    private final Random rand = new Random();
    private int radius;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.radius = config.getInt("radius", 3);
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        World w = location.getWorld();
        int cx = location.getBlockX();
        int cy = location.getBlockY();
        int cz = location.getBlockZ();
        for (int x = cx - this.radius; x <= cx + this.radius; ++x) {
            for (int z = cz - this.radius; z <= cz + this.radius; ++z) {
                if (!this.inRange(x, z, cx, cz, this.radius)) continue;
                Block b = w.getBlockAt(x, cy, z);
                if (BlockUtils.isPathable(b)) {
                    this.smoke(w, b, this.radius);
                    continue;
                }
                if (BlockUtils.isPathable(b = b.getRelative(0, -1, 0))) {
                    this.smoke(w, b, this.radius);
                    continue;
                }
                if (!BlockUtils.isPathable(b = b.getRelative(0, 2, 0))) continue;
                this.smoke(w, b, this.radius);
            }
        }
        return null;
    }

    private void smoke(World w, Block b, int r) {
        Location loc = b.getLocation();
        if (r <= 5) {
            for (int i = 0; i <= 8; i += 2) {
                w.playEffect(loc, Effect.SMOKE, i);
            }
        } else if (r <= 8) {
            w.playEffect(loc, Effect.SMOKE, this.rand.nextInt(9));
            w.playEffect(loc, Effect.SMOKE, this.rand.nextInt(9));
        } else {
            w.playEffect(loc, Effect.SMOKE, this.rand.nextInt(9));
        }
    }

    private boolean inRange(int x1, int z1, int x2, int z2, int r) {
        return this.sq(x1 - x2) + this.sq(z1 - z2) < this.sq(r);
    }

    private int sq(int v) {
        return v * v;
    }
}

