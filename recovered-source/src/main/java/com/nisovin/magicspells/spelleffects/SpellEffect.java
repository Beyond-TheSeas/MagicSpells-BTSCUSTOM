/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spelleffects;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.shaded.effectlib.util.VectorUtils;
import com.nisovin.magicspells.spelleffects.trackers.BuffTracker;
import com.nisovin.magicspells.spelleffects.trackers.OrbitTracker;
import java.util.List;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public abstract class SpellEffect {
    private final Random random = new Random();
    private int delay;
    private double chance;
    private double zOffset;
    private double heightOffset;
    private double forwardOffset;
    private Vector offset;
    private Vector relativeOffset;
    private double maxDistance;
    private double distanceBetween;
    private float orbitXAxis;
    private float orbitYAxis;
    private float orbitZAxis;
    private float orbitRadius;
    private float orbitYOffset;
    private float horizOffset;
    private float horizExpandRadius;
    private float vertExpandRadius;
    private float ticksPerSecond;
    private float distancePerTick;
    private float secondsPerRevolution;
    private int ticksPerRevolution;
    private int horizExpandDelay;
    private int vertExpandDelay;
    private int effectInterval;
    private boolean counterClockwise;
    private List<String> modifiersList;
    private List<String> locationModifiersList;
    private ModifierSet modifiers;
    private ModifierSet locationModifiers;

    public void loadFromString(String string) {
        MagicSpells.plugin.getLogger().warning("Warning: single line effects are being removed, usage encountered: " + string);
    }

    public final void loadFromConfiguration(ConfigurationSection config) {
        this.delay = config.getInt("delay", 0);
        this.chance = config.getDouble("chance", -1.0) / 100.0;
        this.zOffset = config.getDouble("z-offset", 0.0);
        this.heightOffset = config.getDouble("height-offset", 0.0);
        this.forwardOffset = config.getDouble("forward-offset", 0.0);
        String[] offsetStr = config.getString("offset", "0,0,0").split(",");
        String[] relativeStr = config.getString("relative-offset", "0,0,0").split(",");
        this.offset = new Vector(Double.parseDouble(offsetStr[0]), Double.parseDouble(offsetStr[1]), Double.parseDouble(offsetStr[2]));
        this.relativeOffset = new Vector(Double.parseDouble(relativeStr[0]), Double.parseDouble(relativeStr[1]), Double.parseDouble(relativeStr[2]));
        this.maxDistance = config.getDouble("max-distance", 100.0);
        this.distanceBetween = config.getDouble("distance-between", 1.0);
        String path = "orbit-";
        this.orbitXAxis = (float)config.getDouble(path + "x-axis", 0.0);
        this.orbitYAxis = (float)config.getDouble(path + "y-axis", 0.0);
        this.orbitZAxis = (float)config.getDouble(path + "z-axis", 0.0);
        this.orbitRadius = (float)config.getDouble(path + "radius", 1.0);
        this.orbitYOffset = (float)config.getDouble(path + "y-offset", 0.0);
        this.horizOffset = (float)config.getDouble(path + "horiz-offset", 1.0);
        this.horizExpandRadius = (float)config.getDouble(path + "horiz-expand-radius", 0.0);
        this.vertExpandRadius = (float)config.getDouble(path + "vert-expand-radius", 0.0);
        this.secondsPerRevolution = (float)config.getDouble(path + "seconds-per-revolution", 3.0);
        this.horizExpandDelay = config.getInt(path + "horiz-expand-delay", 0);
        this.vertExpandDelay = config.getInt(path + "vert-expand-delay", 0);
        this.effectInterval = config.getInt("effect-interval", 20);
        this.counterClockwise = config.getBoolean(path + "counter-clockwise", false);
        this.modifiersList = config.getStringList("modifiers");
        this.locationModifiersList = config.getStringList("location-modifiers");
        this.maxDistance *= this.maxDistance;
        this.ticksPerSecond = 20.0f / (float)this.effectInterval;
        this.ticksPerRevolution = Math.round(this.ticksPerSecond * this.secondsPerRevolution);
        this.distancePerTick = 6.28f / (this.ticksPerSecond * this.secondsPerRevolution);
        this.loadFromConfig(config);
    }

    public void initializeModifiers() {
        if (this.modifiersList != null) {
            this.modifiers = new ModifierSet(this.modifiersList);
        }
        if (this.locationModifiersList != null) {
            this.locationModifiers = new ModifierSet(this.locationModifiersList);
        }
    }

    protected abstract void loadFromConfig(ConfigurationSection var1);

    private void applyOffsets(Location loc) {
        if (this.offset.getX() != 0.0 || this.offset.getY() != 0.0 || this.offset.getZ() != 0.0) {
            loc.add(this.offset);
        }
        if (this.relativeOffset.getX() != 0.0 || this.relativeOffset.getY() != 0.0 || this.relativeOffset.getZ() != 0.0) {
            loc.add(VectorUtils.rotateVector(this.relativeOffset, loc));
        }
        if (this.zOffset != 0.0) {
            Vector locDirection = loc.getDirection().normalize();
            Vector horizOffset = new Vector(-locDirection.getZ(), 0.0, locDirection.getX()).normalize();
            loc.add(horizOffset.multiply(this.zOffset)).getBlock().getLocation();
        }
        if (this.heightOffset != 0.0) {
            loc.setY(loc.getY() + this.heightOffset);
        }
        if (this.forwardOffset != 0.0) {
            loc.add(loc.getDirection().setY(0).normalize().multiply(this.forwardOffset));
        }
    }

    public Runnable playEffect(Entity entity) {
        if (this.chance > 0.0 && this.chance < 1.0 && this.random.nextDouble() > this.chance) {
            return null;
        }
        if (entity instanceof LivingEntity && this.modifiers != null && !this.modifiers.check((LivingEntity)entity)) {
            return null;
        }
        if (this.delay <= 0) {
            return this.playEffectEntity(entity);
        }
        MagicSpells.scheduleDelayedTask(() -> this.playEffectEntity(entity), this.delay);
        return null;
    }

    protected Runnable playEffectEntity(Entity entity) {
        return this.playEffectLocationReal(entity == null ? null : entity.getLocation());
    }

    public final Runnable playEffect(Location location) {
        if (this.chance > 0.0 && this.chance < 1.0 && this.random.nextDouble() > this.chance) {
            return null;
        }
        if (this.locationModifiers != null && !this.locationModifiers.check(null, location)) {
            return null;
        }
        if (this.delay <= 0) {
            return this.playEffectLocationReal(location);
        }
        MagicSpells.scheduleDelayedTask(() -> this.playEffectLocationReal(location), this.delay);
        return null;
    }

    public final Effect playEffectLib(Location location) {
        if (this.chance > 0.0 && this.chance < 1.0 && this.random.nextDouble() > this.chance) {
            return null;
        }
        if (this.locationModifiers != null && !this.locationModifiers.check(null, location)) {
            return null;
        }
        if (this.delay <= 0) {
            return this.playEffectLibLocationReal(location);
        }
        MagicSpells.scheduleDelayedTask(() -> this.playEffectLibLocationReal(location), this.delay);
        return null;
    }

    public final Entity playEntityEffect(Location location) {
        if (this.chance > 0.0 && this.chance < 1.0 && this.random.nextDouble() > this.chance) {
            return null;
        }
        if (this.locationModifiers != null && !this.locationModifiers.check(null, location)) {
            return null;
        }
        if (this.delay <= 0) {
            return this.playEntityEffectLocationReal(location);
        }
        MagicSpells.scheduleDelayedTask(() -> this.playEffectLibLocationReal(location), this.delay);
        return null;
    }

    public final ArmorStand playArmorStandEffect(Location location, Player caster) {
        if (this.chance > 0.0 && this.chance < 1.0 && this.random.nextDouble() > this.chance) {
            return null;
        }
        if (this.locationModifiers != null && !this.locationModifiers.check(null, location)) {
            return null;
        }
        if (this.delay <= 0) {
            return this.playArmorStandEffectLocationReal(location, caster);
        }
        MagicSpells.scheduleDelayedTask(() -> this.playEffectLibLocationReal(location), this.delay);
        return null;
    }

    private Runnable playEffectLocationReal(Location location) {
        if (location == null) {
            return this.playEffectLocation(null);
        }
        Location loc = location.clone();
        this.applyOffsets(loc);
        return this.playEffectLocation(loc);
    }

    private Effect playEffectLibLocationReal(Location location) {
        if (location == null) {
            return this.playEffectLibLocation(null);
        }
        Location loc = location.clone();
        this.applyOffsets(loc);
        return this.playEffectLibLocation(loc);
    }

    private Entity playEntityEffectLocationReal(Location location) {
        if (location == null) {
            return this.playEntityEffectLocation(null);
        }
        Location loc = location.clone();
        this.applyOffsets(loc);
        return this.playEntityEffectLocation(loc);
    }

    private ArmorStand playArmorStandEffectLocationReal(Location location, Player caster) {
        if (location == null) {
            return this.playArmorStandEffectLocation(null, caster);
        }
        Location loc = location.clone();
        this.applyOffsets(loc);
        return this.playArmorStandEffectLocation(loc, caster);
    }

    protected Runnable playEffectLocation(Location location) {
        return null;
    }

    protected Effect playEffectLibLocation(Location location) {
        return null;
    }

    protected Entity playEntityEffectLocation(Location location) {
        return null;
    }

    protected ArmorStand playArmorStandEffectLocation(Location location, Player caster) {
        return null;
    }

    public Runnable playEffect(Location location1, Location location2) {
        Location loc2;
        if (location1.distanceSquared(location2) > this.maxDistance) {
            return null;
        }
        Location loc1 = location1.clone();
        int c = (int)Math.ceil(loc1.distance(loc2 = location2.clone()) / this.distanceBetween) - 1;
        if (c <= 0) {
            return null;
        }
        Vector v = loc2.toVector().subtract(loc1.toVector()).normalize().multiply(this.distanceBetween);
        Location l = loc1.clone();
        if (this.heightOffset != 0.0) {
            l.setY(l.getY() + this.heightOffset);
        }
        for (int i = 0; i < c; ++i) {
            l.add(v);
            this.playEffect(l);
        }
        return null;
    }

    public BuffTracker playEffectWhileActiveOnEntity(Entity entity, SpellEffectActiveChecker checker) {
        return new BuffTracker(entity, checker, this);
    }

    public OrbitTracker playEffectWhileActiveOrbit(Entity entity, SpellEffectActiveChecker checker) {
        return new OrbitTracker(entity, checker, this);
    }

    public int getDelay() {
        return this.delay;
    }

    public double getChance() {
        return this.chance;
    }

    public double getZOffset() {
        return this.zOffset;
    }

    public double getHeightOffset() {
        return this.heightOffset;
    }

    public double getForwardOffset() {
        return this.forwardOffset;
    }

    public Vector getOffset() {
        return this.offset;
    }

    public Vector getRelativeOffset() {
        return this.relativeOffset;
    }

    public double getMaxDistance() {
        return this.maxDistance;
    }

    public double getDistanceBetween() {
        return this.distanceBetween;
    }

    public float getOrbitXAxis() {
        return this.orbitXAxis;
    }

    public float getOrbitYAxis() {
        return this.orbitYAxis;
    }

    public float getOrbitZAxis() {
        return this.orbitZAxis;
    }

    public float getOrbitRadius() {
        return this.orbitRadius;
    }

    public float getOrbitYOffset() {
        return this.orbitYOffset;
    }

    public float getHorizOffset() {
        return this.horizOffset;
    }

    public float getHorizExpandRadius() {
        return this.horizExpandRadius;
    }

    public float getVertExpandRadius() {
        return this.vertExpandRadius;
    }

    public float getTicksPerSecond() {
        return this.ticksPerSecond;
    }

    public float getDistancePerTick() {
        return this.distancePerTick;
    }

    public float getSecondsPerRevolution() {
        return this.secondsPerRevolution;
    }

    public int getTicksPerRevolution() {
        return this.ticksPerRevolution;
    }

    public int getHorizExpandDelay() {
        return this.horizExpandDelay;
    }

    public int getVertExpandDelay() {
        return this.vertExpandDelay;
    }

    public int getEffectInterval() {
        return this.effectInterval;
    }

    public boolean isCounterClockwise() {
        return this.counterClockwise;
    }

    public ModifierSet getModifiers() {
        return this.modifiers;
    }

    public void playTrackingLinePatterns(Location origin, Location target, Entity originEntity, Entity targetEntity) {
    }

    @FunctionalInterface
    public static interface SpellEffectActiveChecker {
        public boolean isActive(Entity var1);
    }
}

