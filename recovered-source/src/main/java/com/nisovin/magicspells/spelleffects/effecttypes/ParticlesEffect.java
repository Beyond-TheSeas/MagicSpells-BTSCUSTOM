/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Particle
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.material.MaterialData
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.ColorUtil;
import com.nisovin.magicspells.util.Util;
import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.material.MaterialData;

public class ParticlesEffect
extends SpellEffect {
    private Particle particle;
    private String particleName;
    private Material material;
    private byte data;
    private String materialName;
    private String colorHex;
    private Color dustColor;
    private int count;
    private float speed;
    private float xSpread;
    private float ySpread;
    private float zSpread;
    private boolean none = true;
    private final boolean item = false;
    private boolean dust = false;
    private boolean block = false;
    private boolean clientDust;
    private boolean clientDustTransition;
    private float dustSize;
    private double radius;
    private Color dustEndColor;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.particleName = config.getString("particle-name", "EXPLOSION_NORMAL");
        this.clientDust = "dust".equalsIgnoreCase(this.particleName) || "redstone".equalsIgnoreCase(this.particleName) || "dust_color_transition".equalsIgnoreCase(this.particleName);
        this.clientDustTransition = "dust_color_transition".equalsIgnoreCase(this.particleName);
        this.particle = this.clientDust ? Particle.REDSTONE : Util.getParticle(this.particleName);
        this.materialName = config.getString("material", "");
        this.data = (byte)config.getInt("data", 0);
        this.material = Util.getMaterial(this.materialName);
        this.count = config.getInt("count", 5);
        this.speed = (float)config.getDouble("speed", (double)0.2f);
        this.xSpread = (float)config.getDouble("horiz-spread", (double)0.2f);
        this.ySpread = (float)config.getDouble("vert-spread", (double)0.2f);
        this.zSpread = this.xSpread;
        this.xSpread = (float)config.getDouble("x-spread", (double)this.xSpread);
        this.ySpread = (float)config.getDouble("y-spread", (double)this.ySpread);
        this.zSpread = (float)config.getDouble("z-spread", (double)this.zSpread);
        this.colorHex = config.getString("color", "FF0000");
        this.dustColor = ColorUtil.getColorFromHexString(this.colorHex);
        this.dustEndColor = ColorUtil.getColorFromHexString(config.getString("to-color", this.colorHex));
        this.dustSize = (float)config.getDouble("size", 1.0);
        this.radius = config.getDouble("radius", 50.0);
        if ((this.particle == Particle.BLOCK_CRACK || this.particle == Particle.BLOCK_DUST || this.particle == Particle.FALLING_DUST) && this.material != null && this.material.isBlock()) {
            this.block = true;
            this.none = false;
        }
        if (this.particle == null) {
            MagicSpells.error("Wrong particle-name defined! '" + this.particleName + "'");
        }
        if (!(this.particle != Particle.BLOCK_CRACK && this.particle != Particle.BLOCK_DUST && this.particle != Particle.FALLING_DUST || this.material != null && this.material.isBlock())) {
            this.particle = null;
            MagicSpells.error("Wrong material defined! '" + this.materialName + "'");
        }
        if (!(this.particle != Particle.ITEM_CRACK || this.material != null && this.material.isItem())) {
            this.particle = null;
            MagicSpells.error("Wrong material defined! '" + this.materialName + "'");
        }
        if (this.particle == Particle.REDSTONE) {
            this.dust = true;
            if (this.dustColor == null) {
                this.particle = null;
                MagicSpells.error("Wrong color defined! '" + this.colorHex + "'");
            }
        }
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        if (this.particle == null) {
            return null;
        }
        if (this.clientDust) {
            BtsVisualSender.sendDust(location, this.count, this.xSpread, this.ySpread, this.zSpread,
                    this.dustColor, this.dustEndColor, this.dustSize, this.speed, this.radius, this.clientDustTransition);
            return null;
        }
        if (this.block) {
            location.getWorld().spawnParticle(this.particle, location, this.count, (double)this.xSpread, (double)this.ySpread, (double)this.zSpread, (double)this.speed, (Object)new MaterialData(this.material, this.data));
        } else if (this.dust) {
            for (int i = 0; i < this.count; ++i) {
                Location l = location.clone();
                ThreadLocalRandom r = ThreadLocalRandom.current();
                double x = r.nextDouble(2.0) - 1.0;
                double y = r.nextDouble(2.0) - 1.0;
                double z = r.nextDouble(2.0) - 1.0;
                l.add(x * (double)this.xSpread, y * (double)this.ySpread, z * (double)this.zSpread);
                location.getWorld().spawnParticle(this.particle, l, 0, Math.max(0.001, (double)this.dustColor.getRed() / 255.0), (double)this.dustColor.getGreen() / 255.0, (double)this.dustColor.getBlue() / 255.0, 1.0);
            }
        } else if (this.none) {
            location.getWorld().spawnParticle(this.particle, location, this.count, (double)this.xSpread, (double)this.ySpread, (double)this.zSpread, (double)this.speed);
        }
        return null;
    }
}
