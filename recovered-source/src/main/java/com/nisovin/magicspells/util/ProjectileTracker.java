/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.util.NumberConversions
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.util;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.events.ParticleProjectileHitEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.instant.ParticleProjectileSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetChecker;
import com.nisovin.magicspells.util.ValidTargetList;
import com.nisovin.magicspells.util.compat.EventUtil;
import io.papermc.lib.PaperLib;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.util.NumberConversions;
import org.bukkit.util.Vector;

public class ProjectileTracker
implements Runnable {
    private final Random rand = new Random();
    private NoMagicZoneManager zoneManager;
    private Set<Effect> effectSet;
    private Set<Entity> entitySet;
    private Set<ArmorStand> armorStandSet;
    private LivingEntity caster;
    private float power;
    private long startTime;
    private Location startLocation;
    private Location previousLocation;
    private Location currentLocation;
    private Vector currentVelocity;
    private Vector startDirection;
    private Vector effectOffset;
    private int currentX;
    private int currentZ;
    private int counter;
    private int taskId;
    private BoundingBox hitBox;
    private List<Block> nearBlocks;
    private List<LivingEntity> inRange;
    private Set<LivingEntity> immune;
    private int maxHitLimit;
    private ValidTargetChecker entitySpellChecker;
    private ProjectileTracker tracker;
    private ParticleProjectileSpell spell;
    private Set<Material> groundMaterials;
    private Set<Material> disallowedGroundMaterials;
    private ValidTargetList targetList;
    private ModifierSet projectileModifiers;
    private Map<String, Subspell> interactionSpells;
    private boolean stopped = false;
    private double maxDuration;
    private double maxDistanceSquared;
    private boolean hugSurface;
    private boolean changePitch;
    private boolean controllable;
    private boolean stopOnHitGround;
    private boolean stopOnModifierFail;
    private boolean allowCasterInteract;
    private boolean powerAffectsVelocity;
    private boolean hitGround;
    private boolean hitAirAtEnd;
    private boolean hitAirDuring;
    private boolean hitAirAfterDuration;
    private float acceleration;
    private float startXOffset;
    private float startYOffset;
    private float startZOffset;
    private float targetYOffset;
    private float ticksPerSecond;
    private float heightFromSurface;
    private float verticalHitRadius;
    private float horizontalHitRadius;
    private float projectileTurn;
    private float projectileVelocity;
    private float projectileVertOffset;
    private float projectileVertSpread;
    private float projectileHorizOffset;
    private float projectileHorizSpread;
    private double verticalRotation;
    private double horizontalRotation;
    private float projectileVertGravity;
    private float projectileHorizGravity;
    private int tickInterval;
    private int spellInterval;
    private int tickSpellLimit;
    private int maxEntitiesHit;
    private int accelerationDelay;
    private int intermediateEffects;
    private int intermediateHitboxes;
    private int specialEffectInterval;
    private int groundVerticalHitRadius;
    private int groundHorizontalHitRadius;
    private Subspell airSpell;
    private Subspell tickSpell;
    private Subspell entitySpell;
    private Subspell casterSpell;
    private Subspell groundSpell;
    private Subspell durationSpell;
    private Subspell modifierSpell;
    private Subspell entityLocationSpell;
    private int ticks = 0;

    public ProjectileTracker() {
    }

    public ProjectileTracker(LivingEntity caster, float power) {
        this.caster = caster;
        this.power = power;
    }

    public void start(Location from) {
        this.startTime = System.currentTimeMillis();
        if (!this.changePitch) {
            from.setPitch(0.0f);
        }
        this.startLocation = from.clone();
        this.startDirection = this.caster.getLocation().getDirection().normalize();
        Vector horizOffset = new Vector(-this.startDirection.getZ(), 0.0, this.startDirection.getX()).normalize();
        this.startLocation.add(horizOffset.multiply(this.startZOffset)).getBlock().getLocation();
        this.startLocation.add(this.startLocation.getDirection().multiply(this.startXOffset));
        this.startLocation.setY(this.startLocation.getY() + (double)this.startYOffset);
        this.previousLocation = this.startLocation.clone();
        this.currentLocation = this.startLocation.clone();
        this.currentVelocity = from.getDirection();
        this.init();
    }

    public void startTarget(Location from, LivingEntity target) {
        this.startTarget(from, target.getLocation());
    }

    public void startTarget(Location from, Location target) {
        this.startTime = System.currentTimeMillis();
        if (!this.changePitch) {
            from.setPitch(0.0f);
        }
        this.startLocation = from.clone();
        Location targetLoc = target.clone();
        targetLoc.add(0.0, (double)this.targetYOffset, 0.0);
        Vector dir = targetLoc.clone().subtract(from.clone()).toVector();
        this.startDirection = dir.clone().normalize();
        Vector horizOffset = new Vector(-this.startDirection.getZ(), 0.0, this.startDirection.getX()).normalize();
        this.startLocation.add(horizOffset.multiply(this.startZOffset)).getBlock().getLocation();
        this.startLocation.add(this.startLocation.getDirection().multiply(this.startXOffset));
        this.startLocation.setY(this.startLocation.getY() + (double)this.startYOffset);
        dir = targetLoc.clone().subtract(this.startLocation.clone()).toVector();
        this.previousLocation = this.startLocation.clone();
        this.currentLocation = this.startLocation.clone();
        this.currentVelocity = this.setDirection(from, dir).getDirection();
        this.init();
    }

    private void init() {
        this.zoneManager = MagicSpells.getNoMagicZoneManager();
        this.counter = 0;
        if (this.verticalRotation != 0.0) {
            Vector axis = Util.rotateVector(new Vector(0.0, 0.0, 1.0), this.currentLocation);
            this.rotateAroundAxis(this.currentVelocity, axis, this.verticalRotation);
        }
        if (this.horizontalRotation != 0.0) {
            Vector axis = Util.rotateVector(new Vector(0.0, -1.0, 0.0), this.currentLocation);
            this.rotateAroundAxis(this.currentVelocity, axis, this.horizontalRotation);
        }
        if (this.projectileHorizOffset != 0.0f) {
            Util.rotateVector(this.currentVelocity, this.projectileHorizOffset);
        }
        if (this.projectileVertOffset != 0.0f) {
            this.currentVelocity.add(new Vector(0.0f, this.projectileVertOffset, 0.0f)).normalize();
        }
        if (this.projectileVertSpread > 0.0f || this.projectileHorizSpread > 0.0f) {
            float rx = -1.0f + this.rand.nextFloat() * 2.0f;
            float ry = -1.0f + this.rand.nextFloat() * 2.0f;
            float rz = -1.0f + this.rand.nextFloat() * 2.0f;
            this.currentVelocity.add(new Vector(rx * this.projectileHorizSpread, ry * this.projectileVertSpread, rz * this.projectileHorizSpread));
        }
        if (this.hugSurface) {
            this.currentLocation.setY(this.currentLocation.getY() + (double)this.heightFromSurface);
            this.currentVelocity.setY(0).normalize();
            this.currentLocation.setPitch(0.0f);
        }
        if (this.powerAffectsVelocity) {
            this.currentVelocity.multiply(this.power);
        }
        this.currentVelocity.multiply(this.projectileVelocity / this.ticksPerSecond);
        this.nearBlocks = new ArrayList<Block>();
        if (this.targetList != null) {
            this.inRange = new ArrayList<LivingEntity>();
        }
        this.immune = new HashSet<LivingEntity>();
        this.maxHitLimit = 0;
        this.hitBox = new BoundingBox(this.currentLocation, (double)this.horizontalHitRadius, (double)this.verticalHitRadius);
        this.setDirection(this.currentLocation, this.currentVelocity);
        this.tracker = this;
        if (this.spell != null) {
            this.effectSet = this.spell.playEffectsProjectile(EffectPosition.PROJECTILE, this.currentLocation);
            this.entitySet = this.spell.playEntityEffectsProjectile(EffectPosition.PROJECTILE, this.currentLocation);
            this.armorStandSet = this.spell.playArmorStandEffectsProjectile(EffectPosition.PROJECTILE, this.currentLocation, this.caster);
            ParticleProjectileSpell.getProjectileTrackers().add(this.tracker);
        }
        this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, this.tickInterval);
    }

    private void rotateAroundAxis(Vector velocity, Vector axis, double degrees) {
        if (axis.lengthSquared() == 0.0 || velocity.lengthSquared() == 0.0) {
            return;
        }
        axis.normalize();
        double radians = FastMath.toRadians(degrees);
        double sin = FastMath.sin(radians);
        double cos = FastMath.cos(radians);
        double x = velocity.getX();
        double y = velocity.getY();
        double z = velocity.getZ();
        double axisX = axis.getX();
        double axisY = axis.getY();
        double axisZ = axis.getZ();
        double dot = axisX * x + axisY * y + axisZ * z;
        velocity.setX(axisX * dot * (1.0 - cos) + x * cos + (-axisZ * y + axisY * z) * sin);
        velocity.setY(axisY * dot * (1.0 - cos) + y * cos + (axisZ * x - axisX * z) * sin);
        velocity.setZ(axisZ * dot * (1.0 - cos) + z * cos + (-axisY * x + axisX * y) * sin);
    }

    @Override
    public void run() {
        this.currentVelocity = Util.makeFinite(this.currentVelocity);
        this.currentLocation = Util.makeFinite(this.currentLocation);
        this.previousLocation = Util.makeFinite(this.previousLocation);
        if (this.caster != null && !this.caster.isValid()) {
            this.stop(true);
            return;
        }
        if (this.zoneManager.willFizzle(this.currentLocation, (Spell)this.spell)) {
            this.stop(true);
            return;
        }
        if (this.maxDuration > 0.0 && (double)this.startTime + this.maxDuration < (double)System.currentTimeMillis()) {
            if (this.hitAirAfterDuration && this.durationSpell != null && this.durationSpell.isTargetedLocationSpell()) {
                this.durationSpell.castAtLocation(this.caster, this.currentLocation, this.power);
                if (this.spell != null) {
                    this.spell.playEffects(EffectPosition.TARGET, this.currentLocation);
                }
            }
            this.stop(true);
            return;
        }
        if (this.projectileModifiers != null && !this.projectileModifiers.check(this.caster)) {
            if (this.modifierSpell != null) {
                this.modifierSpell.castAtLocation(this.caster, this.currentLocation, this.power);
            }
            if (this.stopOnModifierFail) {
                this.stop(true);
            }
            return;
        }
        if (this.controllable) {
            this.currentVelocity = this.caster.getLocation().getDirection();
            if (this.hugSurface) {
                this.currentVelocity.setY(0).normalize();
            }
            this.currentVelocity.multiply(this.projectileVelocity / this.ticksPerSecond);
            this.setDirection(this.currentLocation, this.currentVelocity);
        }
        this.currentVelocity = Util.makeFinite(this.currentVelocity);
        this.previousLocation = this.currentLocation.clone();
        this.currentLocation.add(this.currentVelocity);
        this.currentLocation = Util.makeFinite(this.currentLocation);
        this.previousLocation = Util.makeFinite(this.previousLocation);
        if (this.hugSurface && (this.currentLocation.getBlockX() != this.currentX || this.currentLocation.getBlockZ() != this.currentZ)) {
            Block b = this.currentLocation.subtract(0.0, (double)this.heightFromSurface, 0.0).getBlock();
            int attempts = 0;
            boolean ok = false;
            while (attempts++ < 10) {
                if (BlockUtils.isPathable((Block)b)) {
                    if (BlockUtils.isPathable((Block)(b = b.getRelative(BlockFace.DOWN)))) {
                        this.currentLocation.add(0.0, -1.0, 0.0);
                        continue;
                    }
                    ok = true;
                    break;
                }
                b = b.getRelative(BlockFace.UP);
                this.currentLocation.add(0.0, 1.0, 0.0);
                if (!BlockUtils.isPathable((Block)b)) continue;
                ok = true;
                break;
            }
            if (!ok) {
                this.stop(true);
                return;
            }
            this.currentLocation.setY((double)((float)((int)this.currentLocation.getY()) + this.heightFromSurface));
            this.currentX = this.currentLocation.getBlockX();
            this.currentZ = this.currentLocation.getBlockZ();
        } else if (this.projectileVertGravity != 0.0f) {
            this.currentVelocity.setY(this.currentVelocity.getY() - (double)(this.projectileVertGravity / this.ticksPerSecond));
        }
        if (this.projectileTurn != 0.0f) {
            Util.rotateVector(this.currentVelocity, this.projectileTurn);
        }
        if (this.projectileHorizGravity != 0.0f) {
            Util.rotateVector(this.currentVelocity, this.projectileHorizGravity / this.ticksPerSecond * (float)this.counter);
        }
        this.setDirection(this.currentLocation, this.currentVelocity);
        if (this.effectSet != null) {
            for (Effect effect : this.effectSet) {
                effect.setLocation(this.currentLocation);
            }
        }
        if (this.armorStandSet != null || this.entitySet != null) {
            Vector dir = this.currentLocation.getDirection().normalize();
            Vector horizOffset = new Vector(dir.getZ(), 0.0, dir.getX()).normalize();
            Location effectLoc = this.currentLocation.clone();
            effectLoc.add(horizOffset.multiply(this.effectOffset.getZ())).getBlock().getLocation();
            effectLoc.add(effectLoc.getDirection().multiply(this.effectOffset.getX()));
            effectLoc.setY(effectLoc.getY() + this.effectOffset.getY());
            effectLoc = Util.makeFinite(effectLoc);
            if (this.armorStandSet != null) {
                for (ArmorStand armorStand : this.armorStandSet) {
                    armorStand.getLocation();
                    armorStand.teleport(effectLoc);
                }
            }
            if (this.entitySet != null) {
                for (Entity entity : this.entitySet) {
                    PaperLib.teleportAsync(entity, effectLoc);
                }
            }
        }
        if (this.spell != null && this.specialEffectInterval > 0 && this.counter % this.specialEffectInterval == 0) {
            this.spell.playEffects(EffectPosition.SPECIAL, this.currentLocation);
        }
        if (this.acceleration != 0.0f && this.accelerationDelay > 0 && this.counter % this.accelerationDelay == 0) {
            this.currentVelocity.multiply(this.acceleration);
        }
        if (this.intermediateEffects > 0) {
            this.playIntermediateEffects(this.previousLocation, this.currentVelocity);
        }
        if (this.intermediateHitboxes > 0) {
            this.checkIntermediateHitboxes(this.previousLocation, this.currentVelocity);
        }
        if (this.stopped) {
            return;
        }
        ++this.counter;
        if (this.hitAirDuring && this.counter % this.spellInterval == 0 && this.tickSpell != null && (this.tickSpellLimit <= 0 || this.ticks < this.tickSpellLimit)) {
            this.tickSpell.castAtLocation(this.caster, this.currentLocation.clone(), this.power);
            ++this.ticks;
        }
        if (this.groundHorizontalHitRadius == 0 || this.groundVerticalHitRadius == 0) {
            this.nearBlocks = new ArrayList<Block>();
            this.nearBlocks.add(this.currentLocation.getBlock());
        } else {
            this.nearBlocks = BlockUtils.getNearbyBlocks(this.currentLocation, this.groundHorizontalHitRadius, this.groundVerticalHitRadius);
        }
        for (Block b : this.nearBlocks) {
            if (!this.groundMaterials.contains(b.getType()) || this.disallowedGroundMaterials.contains(b.getType())) continue;
            if (this.hitGround && this.groundSpell != null) {
                Util.setLocationFacingFromVector(this.previousLocation, this.currentVelocity);
                this.groundSpell.castAtLocation(this.caster, this.previousLocation, this.power);
                if (this.spell != null) {
                    this.spell.playEffects(EffectPosition.TARGET, this.currentLocation);
                }
            }
            if (!this.stopOnHitGround) continue;
            this.stop(true);
            return;
        }
        if (this.currentLocation.distanceSquared(this.startLocation) >= this.maxDistanceSquared) {
            if (this.hitAirAtEnd && this.airSpell != null) {
                this.airSpell.castAtLocation(this.caster, this.currentLocation.clone(), this.power);
                if (this.spell != null) {
                    this.spell.playEffects(EffectPosition.TARGET, this.currentLocation);
                }
            }
            this.stop(true);
            return;
        }
        this.checkHitbox(this.currentLocation);
        if (this.stopped) {
            return;
        }
        if (this.spell == null || this.interactionSpells == null || this.interactionSpells.isEmpty()) {
            return;
        }
        HashSet<ProjectileTracker> toRemove = new HashSet<ProjectileTracker>();
        HashSet<ProjectileTracker> trackers = new HashSet<ProjectileTracker>(ParticleProjectileSpell.getProjectileTrackers());
        for (ProjectileTracker collisionTracker : trackers) {
            if (!this.canInteractWith(collisionTracker)) continue;
            Subspell collisionSpell = this.interactionSpells.get(collisionTracker.spell.getInternalName());
            if (collisionSpell == null) {
                toRemove.add(collisionTracker);
                toRemove.add(this.tracker);
                collisionTracker.stop(false);
                this.tracker.stop(false);
                continue;
            }
            double x = (this.tracker.currentLocation.getX() + collisionTracker.currentLocation.getX()) / 2.0;
            double y = (this.tracker.currentLocation.getY() + collisionTracker.currentLocation.getY()) / 2.0;
            double z = (this.tracker.currentLocation.getZ() + collisionTracker.currentLocation.getZ()) / 2.0;
            Location middleLoc = new Location(this.tracker.currentLocation.getWorld(), x, y, z);
            collisionSpell.castAtLocation(this.tracker.caster, middleLoc, this.tracker.power);
            toRemove.add(collisionTracker);
            toRemove.add(this.tracker);
            collisionTracker.stop(false);
            this.tracker.stop(false);
        }
        ParticleProjectileSpell.getProjectileTrackers().removeAll(toRemove);
        toRemove.clear();
        trackers.clear();
    }

    private boolean canInteractWith(ProjectileTracker collisionTracker) {
        if (collisionTracker == null) {
            return false;
        }
        if (this.tracker == null) {
            return false;
        }
        if (this.tracker.caster == null) {
            return false;
        }
        if (collisionTracker.caster == null) {
            return false;
        }
        if (collisionTracker.equals(this.tracker)) {
            return false;
        }
        if (!this.interactionSpells.containsKey(collisionTracker.spell.getInternalName())) {
            return false;
        }
        if (!collisionTracker.currentLocation.getWorld().equals(this.tracker.currentLocation.getWorld())) {
            return false;
        }
        if (!collisionTracker.hitBox.contains(this.tracker.currentLocation) && !this.tracker.hitBox.contains(collisionTracker.currentLocation)) {
            return false;
        }
        return this.allowCasterInteract || !collisionTracker.caster.equals(this.tracker.caster);
    }

    private Location setDirection(Location loc, Vector v) {
        double _2PI = Math.PI * 2;
        double x = v.getX();
        double z = v.getZ();
        if (x == 0.0 && z == 0.0) {
            loc.setPitch(v.getY() > 0.0 ? -90.0f : 90.0f);
            return loc;
        }
        double theta = FastMath.atan2(-x, z);
        loc.setYaw((float)FastMath.toDegrees((theta + Math.PI * 2) % (Math.PI * 2)));
        double x2 = NumberConversions.square((double)x);
        double z2 = NumberConversions.square((double)z);
        double xz = FastMath.sqrt(x2 + z2);
        loc.setPitch((float)FastMath.toDegrees(FastMath.atan(-v.getY() / xz)));
        return loc;
    }

    private void playIntermediateEffects(Location old, Vector movement) {
        int divideFactor = this.intermediateEffects + 1;
        Vector v = movement.clone();
        v.setX(v.getX() / (double)divideFactor);
        v.setY(v.getY() / (double)divideFactor);
        v.setZ(v.getZ() / (double)divideFactor);
        for (int i = 0; i < this.intermediateEffects; ++i) {
            old = this.setDirection(old.add(v), v);
            if (this.spell == null || this.specialEffectInterval <= 0 || this.counter % this.specialEffectInterval != 0) continue;
            this.spell.playEffects(EffectPosition.SPECIAL, old);
        }
    }

    private void checkIntermediateHitboxes(Location old, Vector movement) {
        int divideFactor = this.intermediateHitboxes + 1;
        Vector v = movement.clone();
        v.setX(v.getX() / (double)divideFactor);
        v.setY(v.getY() / (double)divideFactor);
        v.setZ(v.getZ() / (double)divideFactor);
        for (int i = 0; i < this.intermediateHitboxes; ++i) {
            old = this.setDirection(old.add(v), v);
            this.checkHitbox(old);
        }
    }

    private void checkHitbox(Location currentLoc) {
        if (this.inRange == null) {
            return;
        }
        if (currentLoc == null) {
            return;
        }
        if (currentLoc.getWorld() == null) {
            return;
        }
        this.hitBox.setCenter(currentLoc);
        this.inRange.clear();
        double x = (double)this.horizontalHitRadius / 2.0;
        double y = (double)this.verticalHitRadius / 2.0;
        double z = (double)this.horizontalHitRadius / 2.0;
        for (Entity entityy : currentLoc.getWorld().getNearbyEntities(currentLoc, x, y, z)) {
            LivingEntity entity;
            if (!(entityy instanceof LivingEntity) || !this.targetList.canTarget(this.caster, (Entity)(entity = (LivingEntity)entityy)) || this.immune.contains(entity)) continue;
            this.inRange.add(entity);
        }
        for (int i = 0; i < this.inRange.size(); ++i) {
            LivingEntity e = this.inRange.get(i);
            if (e.isDead()) continue;
            ParticleProjectileHitEvent projectileEvent = new ParticleProjectileHitEvent(this.caster, e, this.tracker, this.spell, this.power);
            EventUtil.call(projectileEvent);
            if (projectileEvent.isCancelled()) {
                this.inRange.remove(i);
                break;
            }
            if (this.entitySpell != null && this.entitySpell.isTargetedEntitySpell()) {
                this.entitySpellChecker = this.entitySpell.getSpell().getValidTargetChecker();
                if (this.entitySpellChecker != null && !this.entitySpellChecker.isValidTarget(e)) {
                    this.inRange.remove(i);
                    break;
                }
                SpellTargetEvent event = new SpellTargetEvent(this.spell, this.caster, e, this.power);
                EventUtil.call(event);
                if (event.isCancelled()) {
                    this.inRange.remove(i);
                    break;
                }
                e = event.getTarget();
                this.power = event.getPower();
                this.entitySpell.castAtEntity(this.caster, e, this.power);
                if (this.spell != null) {
                    this.spell.playEffects(EffectPosition.TARGET, (Entity)e);
                }
            } else if (this.entitySpell != null && this.entitySpell.isTargetedLocationSpell()) {
                this.entitySpell.castAtLocation(this.caster, currentLoc.clone(), this.power);
                if (this.spell != null) {
                    this.spell.playEffects(EffectPosition.TARGET, currentLoc);
                }
            }
            if (this.entityLocationSpell != null) {
                this.entityLocationSpell.castAtLocation(this.caster, currentLoc, this.power);
            }
            this.inRange.remove(i);
            this.immune.add(e);
            ++this.maxHitLimit;
            if (this.maxEntitiesHit <= 0 || this.maxHitLimit < this.maxEntitiesHit) break;
            this.stop(true);
            break;
        }
    }

    public void stop(boolean removeTracker) {
        if (removeTracker && this.spell != null) {
            ParticleProjectileSpell.getProjectileTrackers().remove(this.tracker);
        }
        if (this.spell != null) {
            this.spell.playEffects(EffectPosition.DELAYED, this.currentLocation);
        }
        MagicSpells.cancelTask(this.taskId);
        if (this.effectSet != null) {
            for (Effect effect : this.effectSet) {
                effect.cancel();
            }
        }
        if (this.armorStandSet != null) {
            for (ArmorStand armorStand : this.armorStandSet) {
                armorStand.remove();
            }
        }
        if (this.entitySet != null) {
            for (Entity entity : this.entitySet) {
                entity.remove();
            }
        }
        this.caster = null;
        this.startLocation = null;
        this.previousLocation = null;
        this.currentLocation = null;
        this.currentVelocity = null;
        if (this.immune != null) {
            this.immune.clear();
            this.immune = null;
        }
        if (this.inRange != null) {
            this.inRange.clear();
            this.inRange = null;
        }
        this.stopped = true;
    }

    public LivingEntity getCaster() {
        return this.caster;
    }

    public void setCaster(LivingEntity caster) {
        this.caster = caster;
    }

    public float getPower() {
        return this.power;
    }

    public void setPower(float power) {
        this.power = power;
    }

    public long getStartTime() {
        return this.startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    public Location getStartLocation() {
        return this.startLocation;
    }

    public void setStartLocation(Location startLocation) {
        this.startLocation = startLocation;
    }

    public Location getPreviousLocation() {
        return this.previousLocation;
    }

    public void setPreviousLocation(Location previousLocation) {
        this.previousLocation = previousLocation;
    }

    public Location getCurrentLocation() {
        return this.currentLocation;
    }

    public void setCurrentLocation(Location currentLocation) {
        this.currentLocation = currentLocation;
    }

    public Vector getCurrentVelocity() {
        return this.currentVelocity;
    }

    public void setCurrentVelocity(Vector currentVelocity) {
        this.currentVelocity = currentVelocity;
    }

    public Vector getStartDirection() {
        return this.startDirection;
    }

    public void setStartDirection(Vector startDirection) {
        this.startDirection = startDirection;
    }

    public int getCurrentX() {
        return this.currentX;
    }

    public void setCurrentX(int currentX) {
        this.currentX = currentX;
    }

    public int getCurrentZ() {
        return this.currentZ;
    }

    public void setCurrentZ(int currentZ) {
        this.currentZ = currentZ;
    }

    public int getTaskId() {
        return this.taskId;
    }

    public void setTaskId(int taskId) {
        this.taskId = taskId;
    }

    public BoundingBox getHitBox() {
        return this.hitBox;
    }

    public void setHitBox(BoundingBox hitBox) {
        this.hitBox = hitBox;
    }

    public List<LivingEntity> getInRange() {
        return this.inRange;
    }

    public void setInRange(List<LivingEntity> inRange) {
        this.inRange = inRange;
    }

    public int getMaxHitLimit() {
        return this.maxHitLimit;
    }

    public void setMaxHitLimit(int maxHitLimit) {
        this.maxHitLimit = maxHitLimit;
    }

    public Set<LivingEntity> getImmune() {
        return this.immune;
    }

    public void setImmune(Set<LivingEntity> immune) {
        this.immune = immune;
    }

    public ValidTargetChecker getEntitySpellChecker() {
        return this.entitySpellChecker;
    }

    public void setEntitySpellChecker(ValidTargetChecker entitySpellChecker) {
        this.entitySpellChecker = entitySpellChecker;
    }

    public ProjectileTracker getTracker() {
        return this.tracker;
    }

    public void setTracker(ProjectileTracker tracker) {
        this.tracker = tracker;
    }

    public ParticleProjectileSpell getSpell() {
        return this.spell;
    }

    public void setSpell(ParticleProjectileSpell spell) {
        this.spell = spell;
    }

    public Set<Material> getGroundMaterials() {
        return this.groundMaterials;
    }

    public void setGroundMaterials(Set<Material> groundMaterials) {
        this.groundMaterials = groundMaterials;
    }

    public Set<Material> getDisallowedGroundMaterials() {
        return this.disallowedGroundMaterials;
    }

    public void setDisallowedGroundMaterials(Set<Material> disallowedGroundMaterials) {
        this.disallowedGroundMaterials = disallowedGroundMaterials;
    }

    public ValidTargetList getTargetList() {
        return this.targetList;
    }

    public void setTargetList(ValidTargetList targetList) {
        this.targetList = targetList;
    }

    public ModifierSet getProjectileModifiers() {
        return this.projectileModifiers;
    }

    public void setProjectileModifiers(ModifierSet projectileModifiers) {
        this.projectileModifiers = projectileModifiers;
    }

    public Map<String, Subspell> getInteractionSpells() {
        return this.interactionSpells;
    }

    public void setInteractionSpells(Map<String, Subspell> interactionSpells) {
        this.interactionSpells = interactionSpells;
    }

    public int getCounter() {
        return this.counter;
    }

    public void setCounter(int counter) {
        this.counter = counter;
    }

    public double getMaxDuration() {
        return this.maxDuration;
    }

    public void setMaxDuration(double maxDuration) {
        this.maxDuration = maxDuration;
    }

    public double getMaxDistanceSquared() {
        return this.maxDistanceSquared;
    }

    public void setMaxDistanceSquared(double maxDistanceSquared) {
        this.maxDistanceSquared = maxDistanceSquared;
    }

    public boolean isHugSurface() {
        return this.hugSurface;
    }

    public void setHugSurface(boolean hugSurface) {
        this.hugSurface = hugSurface;
    }

    public boolean isChangePitch() {
        return this.changePitch;
    }

    public void setChangePitch(boolean changePitch) {
        this.changePitch = changePitch;
    }

    public boolean isControllable() {
        return this.controllable;
    }

    public void setControllable(boolean controllable) {
        this.controllable = controllable;
    }

    public boolean isStopOnHitGround() {
        return this.stopOnHitGround;
    }

    public void setStopOnHitGround(boolean stopOnHitGround) {
        this.stopOnHitGround = stopOnHitGround;
    }

    public boolean isStopOnModifierFail() {
        return this.stopOnModifierFail;
    }

    public void setStopOnModifierFail(boolean stopOnModifierFail) {
        this.stopOnModifierFail = stopOnModifierFail;
    }

    public boolean isCasterAllowedToInteract() {
        return this.allowCasterInteract;
    }

    public void setAllowCasterInteract(boolean allowCasterInteract) {
        this.allowCasterInteract = allowCasterInteract;
    }

    public boolean isPowerAffectedByVelocity() {
        return this.powerAffectsVelocity;
    }

    public void setPowerAffectsVelocity(boolean powerAffectsVelocity) {
        this.powerAffectsVelocity = powerAffectsVelocity;
    }

    public boolean canHitGround() {
        return this.hitGround;
    }

    public void setHitGround(boolean hitGround) {
        this.hitGround = hitGround;
    }

    public boolean canHitAirAtEnd() {
        return this.hitAirAtEnd;
    }

    public void setHitAirAtEnd(boolean hitAirAtEnd) {
        this.hitAirAtEnd = hitAirAtEnd;
    }

    public boolean canHitAirDuring() {
        return this.hitAirDuring;
    }

    public void setHitAirDuring(boolean hitAirDuring) {
        this.hitAirDuring = hitAirDuring;
    }

    public boolean canHitAirAfterDuration() {
        return this.hitAirAfterDuration;
    }

    public void setHitAirAfterDuration(boolean hitAirAfterDuration) {
        this.hitAirAfterDuration = hitAirAfterDuration;
    }

    public float getAcceleration() {
        return this.acceleration;
    }

    public void setAcceleration(float acceleration) {
        this.acceleration = acceleration;
    }

    public float getProjectileTurn() {
        return this.projectileTurn;
    }

    public void setProjectileTurn(float projectileTurn) {
        this.projectileTurn = projectileTurn;
    }

    public float getProjectileVelocity() {
        return this.projectileVelocity;
    }

    public void setProjectileVelocity(float projectileVelocity) {
        this.projectileVelocity = projectileVelocity;
    }

    public float getProjectileVertOffset() {
        return this.projectileVertOffset;
    }

    public void setProjectileVertOffset(float projectileVertOffset) {
        this.projectileVertOffset = projectileVertOffset;
    }

    public float getProjectileVertSpread() {
        return this.projectileVertSpread;
    }

    public void setProjectileVertSpread(float projectileVertSpread) {
        this.projectileVertSpread = projectileVertSpread;
    }

    public float getProjectileHorizOffset() {
        return this.projectileHorizOffset;
    }

    public void setProjectileHorizOffset(float projectileHorizOffset) {
        this.projectileHorizOffset = projectileHorizOffset;
    }

    public void setVerticalRotation(double verticalRotation) {
        this.verticalRotation = verticalRotation;
    }

    public void setHorizontalRotation(double horizontalRotation) {
        this.horizontalRotation = horizontalRotation;
    }

    public float getProjectileHorizSpread() {
        return this.projectileHorizSpread;
    }

    public void setProjectileHorizSpread(float projectileHorizSpread) {
        this.projectileHorizSpread = projectileHorizSpread;
    }

    public float getProjectileVertGravity() {
        return this.projectileVertGravity;
    }

    public void setProjectileVertGravity(float projectileVertGravity) {
        this.projectileVertGravity = projectileVertGravity;
    }

    public float getProjectileHorizGravity() {
        return this.projectileHorizGravity;
    }

    public void setProjectileHorizGravity(float projectileHorizGravity) {
        this.projectileHorizGravity = projectileHorizGravity;
    }

    public int getTickInterval() {
        return this.tickInterval;
    }

    public void setTickInterval(int tickInterval) {
        this.tickInterval = tickInterval;
    }

    public int getSpellInterval() {
        return this.spellInterval;
    }

    public void setSpellInterval(int spellInterval) {
        this.spellInterval = spellInterval;
    }

    public int getTickSpellLimit() {
        return this.tickSpellLimit;
    }

    public void setTickSpellLimit(int tickSpellLimit) {
        this.tickSpellLimit = tickSpellLimit;
    }

    public int getMaxEntitiesHit() {
        return this.maxEntitiesHit;
    }

    public void setMaxEntitiesHit(int maxEntitiesHit) {
        this.maxEntitiesHit = maxEntitiesHit;
    }

    public int getAccelerationDelay() {
        return this.accelerationDelay;
    }

    public void setAccelerationDelay(int accelerationDelay) {
        this.accelerationDelay = accelerationDelay;
    }

    public int getIntermediateEffects() {
        return this.intermediateEffects;
    }

    public void setIntermediateEffects(int intermediateEffects) {
        this.intermediateEffects = intermediateEffects;
    }

    public int getIntermediateHitboxes() {
        return this.intermediateHitboxes;
    }

    public void setIntermediateHitboxes(int intermediateHitboxes) {
        this.intermediateHitboxes = intermediateHitboxes;
    }

    public int getSpecialEffectInterval() {
        return this.specialEffectInterval;
    }

    public void setSpecialEffectInterval(int specialEffectInterval) {
        this.specialEffectInterval = specialEffectInterval;
    }

    public int getGroundVerticalHitRadius() {
        return this.groundVerticalHitRadius;
    }

    public void setGroundVerticalHitRadius(int groundVerticalHitRadius) {
        this.groundVerticalHitRadius = groundVerticalHitRadius;
    }

    public int getGroundHorizontalHitRadius() {
        return this.groundHorizontalHitRadius;
    }

    public void setGroundHorizontalHitRadius(int groundHorizontalHitRadius) {
        this.groundHorizontalHitRadius = groundHorizontalHitRadius;
    }

    public float getStartXOffset() {
        return this.startXOffset;
    }

    public void setStartXOffset(float startXOffset) {
        this.startXOffset = startXOffset;
    }

    public float getStartYOffset() {
        return this.startYOffset;
    }

    public void setStartYOffset(float startYOffset) {
        this.startYOffset = startYOffset;
    }

    public float getStartZOffset() {
        return this.startZOffset;
    }

    public void setStartZOffset(float startZOffset) {
        this.startZOffset = startZOffset;
    }

    public float getTargetYOffset() {
        return this.targetYOffset;
    }

    public void setTargetYOffset(float targetYOffset) {
        this.targetYOffset = targetYOffset;
    }

    public Vector getEffectOffset() {
        return this.effectOffset;
    }

    public void setEffectOffset(Vector effectOffset) {
        this.effectOffset = effectOffset;
    }

    public float getTicksPerSecond() {
        return this.ticksPerSecond;
    }

    public void setTicksPerSecond(float ticksPerSecond) {
        this.ticksPerSecond = ticksPerSecond;
    }

    public float getHeightFromSurface() {
        return this.heightFromSurface;
    }

    public void setHeightFromSurface(float heightFromSurface) {
        this.heightFromSurface = heightFromSurface;
    }

    public float getVerticalHitRadius() {
        return this.verticalHitRadius;
    }

    public void setVerticalHitRadius(float verticalHitRadius) {
        this.verticalHitRadius = verticalHitRadius;
    }

    public float getHorizontalHitRadius() {
        return this.horizontalHitRadius;
    }

    public void setHorizontalHitRadius(float horizontalHitRadius) {
        this.horizontalHitRadius = horizontalHitRadius;
    }

    public Subspell getAirSpell() {
        return this.airSpell;
    }

    public void setAirSpell(Subspell airSpell) {
        this.airSpell = airSpell;
    }

    public Subspell getTickSpell() {
        return this.tickSpell;
    }

    public void setTickSpell(Subspell tickSpell) {
        this.tickSpell = tickSpell;
    }

    public Subspell getEntitySpell() {
        return this.entitySpell;
    }

    public void setEntitySpell(Subspell entitySpell) {
        this.entitySpell = entitySpell;
    }

    public Subspell getCasterSpell() {
        return this.casterSpell;
    }

    public void setCasterSpell(Subspell casterSpell) {
        this.casterSpell = casterSpell;
    }

    public Subspell getGroundSpell() {
        return this.groundSpell;
    }

    public void setGroundSpell(Subspell groundSpell) {
        this.groundSpell = groundSpell;
    }

    public Subspell getDurationSpell() {
        return this.durationSpell;
    }

    public void setDurationSpell(Subspell durationSpell) {
        this.durationSpell = durationSpell;
    }

    public Subspell getModifierSpell() {
        return this.modifierSpell;
    }

    public void setModifierSpell(Subspell modifierSpell) {
        this.modifierSpell = modifierSpell;
    }

    public Subspell getEntityLocationSpell() {
        return this.entityLocationSpell;
    }

    public void setEntityLocationSpell(Subspell entityLocationSpell) {
        this.entityLocationSpell = entityLocationSpell;
    }
}
