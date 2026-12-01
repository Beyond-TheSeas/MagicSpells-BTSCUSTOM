/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Particle
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.shaded.effectlib.util.VectorUtils;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.ColorUtil;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

import java.util.Collections;

public class ParticlesPersonalEffect
extends SpellEffect {
    private Particle particle;
    private String particleName;
    private Material material;
    private String materialName;
    private String colorHex;
    private Color dustColor;
    private int count;
    private float speed;
    private float xSpread;
    private float ySpread;
    private float zSpread;
    private final boolean none = true;
    private final boolean item = false;
    private boolean dust;
    private final boolean block = false;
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
    public Runnable playEffectEntity(Entity entity) {
        super.playEffectEntity(entity);
        if (this.particle == null) {
            return null;
        }
        if (!(entity instanceof Player)) {
            return null;
        }
        Location loc = entity.getLocation().clone();
        if (this.getOffset().getX() != 0.0 || this.getOffset().getY() != 0.0 || this.getOffset().getZ() != 0.0) {
            loc.add(this.getOffset());
        }
        if (this.getRelativeOffset().getX() != 0.0 || this.getRelativeOffset().getY() != 0.0 || this.getRelativeOffset().getZ() != 0.0) {
            loc.add(VectorUtils.rotateVector(this.getRelativeOffset(), loc));
        }
        if (this.getZOffset() != 0.0) {
            Vector locDirection = loc.getDirection().normalize();
            Vector horizOffset = new Vector(-locDirection.getZ(), 0.0, locDirection.getX()).normalize();
            loc.add(horizOffset.multiply(this.getZOffset())).getBlock().getLocation();
        }
        if (this.getHeightOffset() != 0.0) {
            loc.setY(loc.getY() + this.getHeightOffset());
        }
        if (this.getForwardOffset() != 0.0) {
            loc.add(loc.getDirection().setY(0).normalize().multiply(this.getForwardOffset()));
        }
        if (this.clientDust) {
            BtsVisualSender.sendDust(loc, this.count, this.xSpread, this.ySpread, this.zSpread, this.dustColor,
                    this.dustEndColor, this.dustSize, this.speed, Collections.singletonList((Player)entity), this.clientDustTransition);
        } else {
            ((Player)entity).spawnParticle(this.particle, loc, this.count, (double)this.xSpread, (double)this.ySpread, (double)this.zSpread, (double)this.speed);
        }
        return null;
    }
}
