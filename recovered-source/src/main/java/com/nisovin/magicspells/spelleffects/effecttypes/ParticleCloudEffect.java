/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Particle
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.AreaEffectCloud
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.ColorUtil;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AreaEffectCloud;

public class ParticleCloudEffect
extends SpellEffect {
    private Particle particle;
    private String particleName;
    private Material material;
    private String materialName;
    private String colorHex;
    private Color dustColor;
    private int color;
    private int duration;
    private float radius;
    private float yOffset;
    private float radiusPerTick;
    private int waitTime;
    private boolean clientDust;
    private boolean clientDustTransition;
    private Color dustEndColor;
    private float dustSize;

    @Override
    public void loadFromConfig(ConfigurationSection config) {
        this.particleName = config.getString("particle-name", "EXPLOSION_NORMAL");
        this.clientDust = "dust".equalsIgnoreCase(this.particleName) || "redstone".equalsIgnoreCase(this.particleName) || "dust_color_transition".equalsIgnoreCase(this.particleName);
        this.clientDustTransition = "dust_color_transition".equalsIgnoreCase(this.particleName);
        this.particle = this.clientDust ? Particle.REDSTONE : Util.getParticle(this.particleName);
        this.materialName = config.getString("material", "");
        this.material = Util.getMaterial(this.materialName);
        this.colorHex = config.getString("color", "FF0000");
        this.dustColor = ColorUtil.getColorFromHexString(this.colorHex);
        this.dustEndColor = ColorUtil.getColorFromHexString(config.getString("to-color", this.colorHex));
        this.dustSize = (float)config.getDouble("size", 1.0);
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
        if (this.particle == Particle.REDSTONE && this.dustColor == null) {
            this.particle = null;
            MagicSpells.error("Wrong color defined! '" + this.colorHex + "'");
        }
        this.color = config.getInt("color", 0xFF0000);
        this.duration = config.getInt("duration", 60);
        this.radius = (float)config.getDouble("radius", 5.0);
        this.yOffset = (float)config.getDouble("y-offset", 0.0);
        this.radiusPerTick = (float)config.getDouble("radius-per-tick", 0.0);
        this.waitTime = config.getInt("wait-time", 0);
    }

    @Override
    public Runnable playEffectLocation(Location location) {
        if (this.particle == null) {
            return null;
        }
        AreaEffectCloud cloud = (AreaEffectCloud)location.getWorld().spawn(location.clone().add(0.0, (double)this.yOffset, 0.0), AreaEffectCloud.class);
        cloud.setParticle(this.particle);
        cloud.setColor(this.clientDust ? this.dustColor : Color.fromRGB((int)this.color));
        cloud.setRadius(this.radius);
        cloud.setDuration(this.duration);
        cloud.setRadiusPerTick(this.radiusPerTick);
        cloud.setWaitTime(this.waitTime);
        if (this.clientDust) BtsVisualSender.registerDustCloud(cloud, this.dustColor, this.dustEndColor, this.dustSize, this.clientDustTransition);
        return null;
    }
}
