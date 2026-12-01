/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Color
 *  org.bukkit.Location
 *  org.bukkit.Particle
 *  org.bukkit.block.Block
 *  org.bukkit.entity.AreaEffectCloud
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.projectiles.ProjectileSource
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.ColorUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.entity.AreaEffectCloud;
import org.bukkit.entity.LivingEntity;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.projectiles.ProjectileSource;

public class ParticleCloudSpell
extends TargetedSpell
implements TargetedLocationSpell,
TargetedEntitySpell {
    private String customName = this.getConfigString("custom-name", null);
    private final Particle particle;
    private final String particleName;
    private final int color;
    private final int waitTime;
    private final int ticksDuration;
    private final int durationOnUse;
    private final int reapplicationDelay;
    private final float radius;
    private final float radiusOnUse;
    private final float radiusPerTick;
    private final boolean useGravity;
    private final boolean canTargetEntities;
    private final boolean canTargetLocation;
    private final Set<PotionEffect> potionEffects;

    public ParticleCloudSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.customName != null) {
            this.customName = Util.colorize(this.customName);
        }
        this.particleName = this.getConfigString("particle-name", "EXPLOSION_NORMAL");
        this.particle = Util.getParticle(this.particleName);
        if (this.particle == null) {
            MagicSpells.error("ParticleCloudSpell '" + this.internalName + "' has a wrong particle-name defined! '" + this.particleName + "'");
        }
        this.color = this.getConfigInt("color", 0xFF0000);
        this.waitTime = this.getConfigInt("wait-time-ticks", 10);
        this.ticksDuration = this.getConfigInt("duration-ticks", 60);
        this.durationOnUse = this.getConfigInt("duration-ticks-on-use", 0);
        this.reapplicationDelay = this.getConfigInt("reapplication-delay-ticks", 60);
        this.radius = this.getConfigFloat("radius", 5.0f);
        this.radiusOnUse = this.getConfigFloat("radius-on-use", 0.0f);
        this.radiusPerTick = this.getConfigFloat("radius-per-tick", 0.0f);
        this.useGravity = this.getConfigBoolean("use-gravity", false);
        this.canTargetEntities = this.getConfigBoolean("can-target-entities", true);
        this.canTargetLocation = this.getConfigBoolean("can-target-location", true);
        List<String> potionEffectStrings = this.getConfigStringList("potion-effects", null);
        if (potionEffectStrings == null) {
            potionEffectStrings = new ArrayList<String>();
        }
        this.potionEffects = new HashSet<PotionEffect>();
        for (String effect : potionEffectStrings) {
            this.potionEffects.add(ParticleCloudSpell.getPotionEffectFromString(effect));
        }
    }

    private static PotionEffect getPotionEffectFromString(String s) {
        String[] splits = s.split(" ");
        PotionEffectType type = Util.getPotionEffectType(splits[0]);
        int durationTicks = Integer.parseInt(splits[1]);
        int amplifier = Integer.parseInt(splits[2]);
        boolean ambient = Boolean.parseBoolean(splits[3]);
        boolean particles = Boolean.parseBoolean(splits[4]);
        Color color = ColorUtil.getColorFromHexString(splits[5]);
        return new PotionEffect(type, durationTicks, amplifier, ambient, particles, color);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Block targetBlock;
            TargetInfo<LivingEntity> targetEntityInfo;
            Location locToSpawn = null;
            if (this.canTargetEntities && (targetEntityInfo = this.getTargetedEntity(livingEntity, power)) != null && targetEntityInfo.getTarget() != null) {
                locToSpawn = targetEntityInfo.getTarget().getLocation();
            }
            if (this.canTargetLocation && locToSpawn == null && (targetBlock = this.getTargetedBlock(livingEntity, power)) != null) {
                locToSpawn = targetBlock.getLocation().add(0.5, 1.0, 0.5);
            }
            if (locToSpawn == null) {
                return this.noTarget(livingEntity);
            }
            AreaEffectCloud cloud = this.spawnCloud(locToSpawn);
            cloud.setSource((ProjectileSource)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (!this.canTargetLocation) {
            return false;
        }
        AreaEffectCloud cloud = this.spawnCloud(target.getBlock().getLocation().add(0.5, 1.0, 0.5));
        cloud.setSource((ProjectileSource)caster);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return this.castAtLocation(null, target.getBlock().getLocation().add(0.5, 1.0, 0.5), power);
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.canTargetEntities) {
            return false;
        }
        AreaEffectCloud cloud = this.spawnCloud(target.getLocation());
        cloud.setSource((ProjectileSource)caster);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return this.castAtEntity(null, target, power);
    }

    private AreaEffectCloud spawnCloud(Location loc) {
        AreaEffectCloud cloud = (AreaEffectCloud)loc.getWorld().spawn(loc, AreaEffectCloud.class);
        cloud.setParticle(this.particle);
        cloud.setColor(Color.fromRGB((int)this.color));
        cloud.setRadius(this.radius);
        cloud.setGravity(this.useGravity);
        cloud.setWaitTime(this.waitTime);
        cloud.setDuration(this.ticksDuration);
        cloud.setDurationOnUse(this.durationOnUse);
        cloud.setRadiusOnUse(this.radiusOnUse);
        cloud.setRadiusPerTick(this.radiusPerTick);
        cloud.setReapplicationDelay(this.reapplicationDelay);
        for (PotionEffect eff : this.potionEffects) {
            cloud.addCustomEffect(eff, true);
        }
        if (this.customName != null) {
            cloud.setCustomName(this.customName);
            cloud.setCustomNameVisible(true);
        }
        return cloud;
    }
}

