/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.util.Vector;

public class NovaSpell
extends TargetedSpell
implements TargetedLocationSpell,
TargetedEntitySpell {
    private Material material;
    private final String materialName = this.getConfigString("type", "water");
    private final Vector relativeOffset;
    private Subspell spellOnEnd;
    private Subspell locationSpell;
    private Subspell spellOnWaveRemove;
    private final String spellOnEndName;
    private final String locationSpellName;
    private final String spellOnWaveRemoveName;
    private final int radius;
    private final int startRadius;
    private final RingOffsets[] circleRingOffsets;
    private final int heightPerTick;
    private final int novaTickInterval;
    private int expandingRadiusChange;
    private double visibleRange;
    private final boolean pointBlank;
    private final boolean circleShape;
    private final boolean removePreviousBlocks;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;

    public NovaSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.material = Util.getMaterial(this.materialName);
        if (this.material == null || !this.material.isBlock()) {
            MagicSpells.error("NovaSpell '" + this.internalName + "' has an invalid block type defined!");
            this.material = null;
        }
        this.relativeOffset = this.getConfigVector("relative-offset", "0,0,0");
        this.spellOnEndName = this.getConfigString("spell-on-end", "");
        this.locationSpellName = this.getConfigString("spell", "");
        this.spellOnWaveRemoveName = this.getConfigString("spell-on-wave-remove", "");
        this.radius = this.getConfigInt("radius", 3);
        this.startRadius = this.getConfigInt("start-radius", 0);
        this.circleRingOffsets = new RingOffsets[Math.max(1, this.radius + 1)];
        this.heightPerTick = this.getConfigInt("height-per-tick", 0);
        this.novaTickInterval = this.getConfigInt("expand-interval", 5);
        this.expandingRadiusChange = this.getConfigInt("expanding-radius-change", 1);
        if (this.expandingRadiusChange < 1) {
            this.expandingRadiusChange = 1;
        }
        this.visibleRange = Math.max(this.getConfigDouble("visible-range", 20.0), 20.0);
        if (this.visibleRange > (double)MagicSpells.getGlobalRadius()) {
            this.visibleRange = MagicSpells.getGlobalRadius();
        }
        this.pointBlank = this.getConfigBoolean("point-blank", true);
        this.circleShape = this.getConfigBoolean("circle-shape", false);
        this.removePreviousBlocks = this.getConfigBoolean("remove-previous-blocks", true);
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.locationSpell = new Subspell(this.locationSpellName);
        if (!this.locationSpell.process() || !this.locationSpell.isTargetedLocationSpell()) {
            if (!this.locationSpellName.isEmpty()) {
                MagicSpells.error("NovaSpell " + this.internalName + " has an invalid spell defined!");
            }
            this.locationSpell = null;
        }
        this.spellOnWaveRemove = new Subspell(this.spellOnWaveRemoveName);
        if (!this.spellOnWaveRemove.process() || !this.spellOnWaveRemove.isTargetedLocationSpell()) {
            if (!this.spellOnWaveRemoveName.isEmpty()) {
                MagicSpells.error("NovaSpell " + this.internalName + " has an invalid spell-on-wave-remove defined!");
            }
            this.spellOnWaveRemove = null;
        }
        this.spellOnEnd = new Subspell(this.spellOnEndName);
        if (!this.spellOnEnd.process() || !this.spellOnEnd.isTargetedLocationSpell()) {
            if (!this.spellOnEndName.isEmpty()) {
                MagicSpells.error("NovaSpell " + this.internalName + " has an invalid spell-on-end defined!");
            }
            this.spellOnEnd = null;
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState spellCastState, float power, String[] strings) {
        if (spellCastState == Spell.SpellCastState.NORMAL) {
            Location loc = this.pointBlank ? livingEntity.getLocation() : this.getTargetedBlock(livingEntity, power).getLocation();
            this.createNova(livingEntity, loc, power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity livingEntity, float v) {
        this.createNova(caster, livingEntity.getLocation(), v);
        return false;
    }

    @Override
    public boolean castAtEntity(LivingEntity livingEntity, float v) {
        return false;
    }

    @Override
    public boolean castAtLocation(LivingEntity livingEntity, Location location, float v) {
        this.createNova(livingEntity, location, v);
        return false;
    }

    @Override
    public boolean castAtLocation(Location location, float v) {
        return false;
    }

    private void createNova(LivingEntity livingEntity, Location loc, float power) {
        if (this.material == null) {
            return;
        }
        Location startLoc = loc.clone();
        Vector direction = livingEntity.getLocation().getDirection().normalize();
        Vector horizOffset = new Vector(-direction.getZ(), 0.0, direction.getX()).normalize();
        startLoc.add(horizOffset.multiply(this.relativeOffset.getZ())).getBlock().getLocation();
        startLoc.add(direction.setY(0).normalize().multiply(this.relativeOffset.getX()));
        startLoc.add(0.0, this.relativeOffset.getY(), 0.0);
        Collection<Entity> nearbyEntities = startLoc.getWorld().getNearbyEntities(startLoc, this.visibleRange, this.visibleRange, this.visibleRange);
        ArrayList<Player> nearby = new ArrayList<Player>();
        for (Entity e : nearbyEntities) {
            if (!(e instanceof Player)) continue;
            nearby.add((Player)e);
        }
        if (!this.circleShape) {
            new NovaTrackerSquare(nearby, startLoc.getBlock(), this.material, livingEntity, this.radius, this.novaTickInterval, this.expandingRadiusChange, power);
        } else {
            new NovaTrackerCircle(nearby, startLoc.getBlock(), this.material, livingEntity, this.radius, this.novaTickInterval, this.expandingRadiusChange, power);
        }
    }

    private static final class RingOffsets {
        private static final RingOffsets EMPTY = new RingOffsets(new int[0], new int[0]);
        private final int[] x;
        private final int[] z;

        private RingOffsets(int[] x, int[] z) {
            this.x = x;
            this.z = z;
        }
    }

    private RingOffsets getCircleRingOffsets(int radius) {
        if (radius <= 0) {
            return RingOffsets.EMPTY;
        }
        RingOffsets offsets = this.circleRingOffsets[radius];
        if (offsets != null) {
            return offsets;
        }
        int amount = radius * 64;
        int[] x = new int[amount];
        int[] z = new int[amount];
        double increment = Math.PI * 2 / amount;
        for (int i = 0; i < amount; ++i) {
            double angle = i * increment;
            x[i] = (int)Math.floor(0.5 + radius * Math.cos(angle));
            z[i] = (int)Math.floor(0.5 + radius * Math.sin(angle));
        }
        offsets = new RingOffsets(x, z);
        this.circleRingOffsets[radius] = offsets;
        return offsets;
    }

    private class NovaTrackerCircle
    implements Runnable {
        private final Material matNova;
        private final List<Player> nearby;
        private final Set<Block> blocks;
        private final LivingEntity caster;
        private final World world;
        private final int centerX;
        private final int centerY;
        private final int centerZ;
        private final float power;
        private final int radiusNova;
        private final int radiusChange;
        private final int taskId;
        private int count;

        private NovaTrackerCircle(List<Player> nearby, Block center, Material mat, LivingEntity caster, int radius, int tickInterval, int activeRadiusChange, float power) {
            this.nearby = nearby;
            this.world = center.getWorld();
            this.centerX = center.getX();
            this.centerY = center.getY();
            this.centerZ = center.getZ();
            this.matNova = mat;
            this.caster = caster;
            this.power = power;
            this.radiusNova = radius;
            this.blocks = new HashSet<Block>();
            this.radiusChange = activeRadiusChange;
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, tickInterval);
            this.count = 0;
        }

        @Override
        public void run() {
            Block b2;
            int temp = (this.count++ + NovaSpell.this.startRadius) * this.radiusChange;
            if (NovaSpell.this.removePreviousBlocks) {
                for (Block oldBlock : this.blocks) {
                    Location blockLocation = oldBlock.getLocation();
                    Material blockType = oldBlock.getType();
                    byte blockData = oldBlock.getData();
                    for (Player p : this.nearby) {
                        p.sendBlockChange(blockLocation, blockType, blockData);
                    }
                    if (NovaSpell.this.spellOnWaveRemove != null) {
                        NovaSpell.this.spellOnWaveRemove.castAtLocation(this.caster, blockLocation.clone().add(0.5, 0.0, 0.5), this.power);
                    }
                }
                this.blocks.clear();
            }
            if (temp > this.radiusNova + 1) {
                this.stop();
                return;
            }
            if (temp > this.radiusNova) {
                return;
            }
            int y = this.centerY + this.count * NovaSpell.this.heightPerTick;
            if (NovaSpell.this.startRadius == 0 && temp == 0) {
                b2 = this.getSurfaceBlock(this.world.getBlockAt(this.centerX, y, this.centerZ));
                if (!this.isDisplayBlock(b2)) {
                    return;
                }
                if (this.blocks.contains(b2)) {
                    return;
                }
                Location blockLocation = b2.getLocation();
                for (Player p : this.nearby) {
                    p.sendBlockChange(blockLocation, this.matNova, (byte)0);
                }
                this.blocks.add(b2);
                if (NovaSpell.this.locationSpell != null) {
                    NovaSpell.this.locationSpell.castAtLocation(this.caster, blockLocation.clone().add(0.5, 0.0, 0.5), this.power);
                }
            }
            RingOffsets offsets = NovaSpell.this.getCircleRingOffsets(temp);
            for (int i = 0; i < offsets.x.length; ++i) {
                b2 = this.getSurfaceBlock(this.world.getBlockAt(this.centerX + offsets.x[i], y, this.centerZ + offsets.z[i]));
                if (this.isDisplayBlock(b2) && !this.blocks.contains(b2)) {
                    Location blockLocation = b2.getLocation();
                    for (Player p : this.nearby) {
                        p.sendBlockChange(blockLocation, this.matNova, (byte)0);
                    }
                    this.blocks.add(b2);
                    if (NovaSpell.this.locationSpell != null) {
                        NovaSpell.this.locationSpell.castAtLocation(this.caster, blockLocation.clone().add(0.5, 0.0, 0.5), this.power);
                    }
                }
            }
        }

        private Block getSurfaceBlock(Block block) {
            Material type = block.getType();
            if (this.isDisplayMaterial(type)) {
                Block under = block.getRelative(BlockFace.DOWN);
                if (this.isDisplayMaterial(under.getType())) {
                    return under;
                }
            } else {
                Block above = block.getRelative(BlockFace.UP);
                if (this.isDisplayMaterial(above.getType())) {
                    return above;
                }
            }
            return block;
        }

        private boolean isDisplayBlock(Block block) {
            return this.isDisplayMaterial(block.getType());
        }

        private boolean isDisplayMaterial(Material material) {
            return BlockUtils.isAir(material) || material == Material.LONG_GRASS;
        }

        private void stop() {
            for (Block b : this.blocks) {
                Location blockLocation = b.getLocation();
                Material blockType = b.getType();
                byte blockData = b.getData();
                for (Player p : this.nearby) {
                    p.sendBlockChange(blockLocation, blockType, blockData);
                }
                if (NovaSpell.this.spellOnEnd == null) continue;
                NovaSpell.this.spellOnEnd.castAtLocation(this.caster, blockLocation.clone().add(0.5, 0.0, 0.5), this.power);
            }
            this.blocks.clear();
            MagicSpells.cancelTask(this.taskId);
        }

        private boolean novaspellutil(LivingEntity caster, LivingEntity target, float power) {
            double dam = this.calcDamage((Player)caster, NovaSpell.this.damage, power);
            if (caster != null && NovaSpell.this.checkPlugins && dam > 0.0) {
                MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, dam);
                EventUtil.call((Event)event);
                if (event.isCancelled()) {
                    return false;
                }
                if (!NovaSpell.this.avoidDamageModification) {
                    dam = event.getDamage();
                }
            }
            if (dam > 0.0) {
                if (NovaSpell.this.ignoreArmor) {
                    double health = target.getHealth() - dam;
                    if (health < 0.0) {
                        health = 0.0;
                    }
                    target.setHealth(health);
                    target.playEffect(EntityEffect.HURT);
                } else if (caster != null) {
                    target.damage(dam, (Entity)caster);
                } else {
                    target.damage(dam);
                }
            }
            return true;
        }

        public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
            if (!NovaSpell.this.validTargetList.canTarget(caster, (Entity)target)) {
                return false;
            }
            this.novaspellutil(caster, target, power);
            NovaSpell.this.playSpellEffects((Entity)caster, (Entity)target);
            return true;
        }

        public boolean castAtEntity(LivingEntity target, float power) {
            if (!NovaSpell.this.validTargetList.canTarget((Entity)target)) {
                return false;
            }
            this.novaspellutil(null, target, power);
            NovaSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
            return true;
        }

        private double calcDamage(Player caster, double damage, float power) {
            if (NovaSpell.this.eqDamage == null) {
                return damage * (double)power;
            }
            Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, NovaSpell.this.eqDamage));
            BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
            return result.doubleValue() * (double)power;
        }
    }

    private class NovaTrackerSquare
    implements Runnable {
        private final Material matNova;
        private final List<Player> nearby;
        private final Set<Block> blocks;
        private final LivingEntity caster;
        private final Block center;
        private final float power;
        private final int radiusNova;
        private final int radiusChange;
        private final int taskId;
        private int count;
        private int temp;

        private NovaTrackerSquare(List<Player> nearby, Block center, Material mat, LivingEntity caster, int radius, int tickInterval, int activeRadiusChange, float power) {
            this.nearby = nearby;
            this.center = center;
            this.matNova = mat;
            this.caster = caster;
            this.power = power;
            this.radiusNova = radius;
            this.blocks = new HashSet<Block>();
            this.radiusChange = activeRadiusChange;
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, tickInterval);
            this.count = 0;
            this.temp = 0;
        }

        @Override
        public void run() {
            this.temp = this.count++;
            this.temp += NovaSpell.this.startRadius;
            this.temp *= this.radiusChange;
            if (NovaSpell.this.removePreviousBlocks) {
                for (Block b : this.blocks) {
                    for (Player p : this.nearby) {
                        p.sendBlockChange(b.getLocation(), b.getType(), b.getData());
                    }
                    if (NovaSpell.this.spellOnWaveRemove == null) continue;
                    NovaSpell.this.spellOnWaveRemove.castAtLocation(this.caster, b.getLocation().add(0.5, 0.0, 0.5), this.power);
                }
                this.blocks.clear();
            }
            if (this.temp > this.radiusNova + 1) {
                this.stop();
                return;
            }
            if (this.temp > this.radiusNova) {
                return;
            }
            int bx = this.center.getX();
            int y = this.center.getY();
            int bz = this.center.getZ();
            y += this.count * NovaSpell.this.heightPerTick;
            for (int x = bx - this.temp; x <= bx + this.temp; ++x) {
                for (int z = bz - this.temp; z <= bz + this.temp; ++z) {
                    if (Math.abs(x - bx) != this.temp && Math.abs(z - bz) != this.temp) continue;
                    Block b = this.center.getWorld().getBlockAt(x, y, z);
                    if (BlockUtils.isAir(b.getType()) || b.getType() == Material.LONG_GRASS) {
                        Block under = b.getRelative(BlockFace.DOWN);
                        if (BlockUtils.isAir(under.getType()) || under.getType() == Material.LONG_GRASS) {
                            b = under;
                        }
                    } else if (BlockUtils.isAir(b.getRelative(BlockFace.UP).getType()) || b.getRelative(BlockFace.UP).getType() == Material.LONG_GRASS) {
                        b = b.getRelative(BlockFace.UP);
                    }
                    if (!BlockUtils.isAir(b.getType()) && b.getType() != Material.LONG_GRASS || this.blocks.contains(b)) continue;
                    for (Player p : this.nearby) {
                        p.sendBlockChange(b.getLocation(), this.matNova, (byte)0);
                    }
                    this.blocks.add(b);
                    if (NovaSpell.this.locationSpell == null) continue;
                    NovaSpell.this.locationSpell.castAtLocation(this.caster, b.getLocation().add(0.5, 0.0, 0.5), this.power);
                }
            }
        }

        private void stop() {
            for (Block b : this.blocks) {
                for (Player p : this.nearby) {
                    p.sendBlockChange(b.getLocation(), b.getType(), b.getData());
                }
                if (NovaSpell.this.spellOnEnd == null) continue;
                NovaSpell.this.spellOnEnd.castAtLocation(this.caster, b.getLocation().add(0.5, 0.0, 0.5), this.power);
            }
            this.blocks.clear();
            MagicSpells.cancelTask(this.taskId);
        }
    }
}
