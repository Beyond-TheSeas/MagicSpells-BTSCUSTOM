/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.attribute.Attribute
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.metadata.FixedMetadataValue
 *  org.bukkit.metadata.MetadataValue
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.util.EulerAngle
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.metadata.MetadataValue;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

public class BlockBeamSpell
extends InstantSpell
implements TargetedLocationSpell,
TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private final Set<List<LivingEntity>> listSet = new HashSet<List<LivingEntity>>();
    private ItemStack headItem;
    private Material material;
    private final Vector relativeOffset;
    private final Vector targetRelativeOffset;
    private final int removeDelay;
    private final double health;
    private final double hitRadius;
    private final double maxDistance;
    private final double verticalHitRadius;
    private float gravity;
    private final float yOffset;
    private float interval;
    private final float rotation;
    private final float rotationX;
    private final float rotationY;
    private final float rotationZ;
    private final float beamVertOffset;
    private final float beamHorizOffset;
    private final float beamSpread;
    private final float beamVerticalSpread;
    private final float beamHorizontalSpread;
    private final boolean small;
    private final boolean hpFix;
    private final boolean changePitch;
    private final boolean stopOnHitEntity;
    private final boolean stopOnHitGround;
    private Subspell hitSpell;
    private Subspell endSpell;
    private Subspell groundSpell;
    private final String hitSpellName;
    private final String endSpellName;
    private final String groundSpellName;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;
    private NoMagicZoneManager zoneManager;

    public BlockBeamSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        String item = this.getConfigString("block-type", "stone");
        MagicItem magicItem = MagicItems.getMagicItemFromString(item);
        if (magicItem != null && magicItem.getItemStack() != null) {
            this.headItem = magicItem.getItemStack();
        } else {
            this.material = Util.getMaterial(item);
            if (this.material != null && this.material.isBlock()) {
                this.headItem = new ItemStack(this.material);
            } else {
                MagicSpells.error("BlockBeamSpell '" + this.internalName + "' has an invalid block-type defined!");
            }
        }
        this.relativeOffset = this.getConfigVector("relative-offset", "0,0.5,0");
        this.targetRelativeOffset = this.getConfigVector("target-relative-offset", "0,0.5,0");
        this.removeDelay = this.getConfigInt("remove-delay", 40);
        this.health = this.getConfigDouble("health", 2000.0);
        this.hitRadius = this.getConfigDouble("hit-radius", 2.0);
        this.maxDistance = this.getConfigDouble("max-distance", 30.0);
        this.verticalHitRadius = this.getConfigDouble("vertical-hit-radius", 2.0);
        this.gravity = this.getConfigFloat("gravity", 0.0f);
        this.yOffset = this.getConfigFloat("y-offset", 0.0f);
        this.interval = this.getConfigFloat("interval", 1.0f);
        this.rotation = this.getConfigFloat("rotation", 0.0f);
        this.rotationX = this.getConfigFloat("rotation-x", 0.0f);
        this.rotationY = this.getConfigFloat("rotation-y", 0.0f);
        this.rotationZ = this.getConfigFloat("rotation-z", 0.0f);
        this.beamVertOffset = this.getConfigFloat("beam-vert-offset", 0.0f);
        this.beamHorizOffset = this.getConfigFloat("beam-horiz-offset", 0.0f);
        this.beamSpread = this.getConfigFloat("beam-spread", 0.0f);
        this.beamVerticalSpread = this.getConfigFloat("beam-vertical-spread", this.beamSpread);
        this.beamHorizontalSpread = this.getConfigFloat("beam-horizontal-spread", this.beamSpread);
        this.small = this.getConfigBoolean("small", false);
        this.hpFix = this.getConfigBoolean("use-hp-fix", false);
        this.changePitch = this.getConfigBoolean("change-pitch", true);
        this.stopOnHitEntity = this.getConfigBoolean("stop-on-hit-entity", false);
        this.stopOnHitGround = this.getConfigBoolean("stop-on-hit-ground", false);
        this.hitSpellName = this.getConfigString("spell", "");
        this.endSpellName = this.getConfigString("spell-on-end", "");
        this.groundSpellName = this.getConfigString("spell-on-hit-ground", "");
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
        this.gravity *= -1.0f;
        if ((double)this.interval < 0.01) {
            this.interval = 0.01f;
        }
        if (this.yOffset != 0.0f) {
            this.relativeOffset.setY(this.yOffset);
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        this.hitSpell = new Subspell(this.hitSpellName);
        if (!this.hitSpell.process()) {
            if (!this.hitSpellName.isEmpty()) {
                MagicSpells.error("BlockBeamSpell '" + this.internalName + "' has an invalid spell defined!");
            }
            this.hitSpell = null;
        }
        this.endSpell = new Subspell(this.endSpellName);
        if (!this.endSpell.process() || !this.endSpell.isTargetedLocationSpell()) {
            if (!this.endSpellName.isEmpty()) {
                MagicSpells.error("BlockBeamSpell '" + this.internalName + "' has an invalid spell-on-end defined!");
            }
            this.endSpell = null;
        }
        this.groundSpell = new Subspell(this.groundSpellName);
        if (!this.groundSpell.process() || !this.groundSpell.isTargetedLocationSpell()) {
            if (!this.groundSpellName.isEmpty()) {
                MagicSpells.error("BlockBeamSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            }
            this.groundSpell = null;
        }
        this.zoneManager = MagicSpells.getNoMagicZoneManager();
    }

    @Override
    public void turnOff() {
        for (List<LivingEntity> entityList : this.listSet) {
            for (LivingEntity entity : entityList) {
                entity.remove();
            }
        }
        this.listSet.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            new BlockBeam(livingEntity, livingEntity.getLocation(), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        new BlockBeam(caster, caster.getLocation(), target, power);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    @Override
    public boolean castAtLocation(LivingEntity livingEntity, Location location, float v) {
        new BlockBeam(livingEntity, location, v);
        return true;
    }

    @Override
    public boolean castAtLocation(Location location, float v) {
        return false;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        new BlockBeam(caster, from, target, power);
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        return false;
    }

    @EventHandler(ignoreCancelled=true)
    public void onSpellTarget(SpellTargetEvent e) {
        LivingEntity target = e.getTarget();
        if (target.hasMetadata("MSBlockBeam")) {
            e.setCancelled(true);
        }
    }

    private class BlockBeam {
        private final LivingEntity caster;
        private LivingEntity target;
        private final float power;
        private final Location startLoc;
        private Location currentLoc;
        private final Set<Entity> immune;
        private final List<LivingEntity> armorStandList;
        private final ItemStack helmet;

        private BlockBeam(LivingEntity caster, Location from, float power) {
            this.caster = caster;
            this.power = power;
            this.helmet = BlockBeamSpell.this.headItem;
            this.startLoc = from.clone();
            if (!BlockBeamSpell.this.changePitch) {
                this.startLoc.setPitch(0.0f);
            }
            this.immune = new HashSet<Entity>();
            this.armorStandList = new ArrayList<LivingEntity>();
            this.shootBeam();
        }

        private BlockBeam(LivingEntity caster, Location from, LivingEntity target, float power) {
            this.caster = caster;
            this.target = target;
            this.power = power;
            this.helmet = new ItemStack(BlockBeamSpell.this.material);
            this.startLoc = from.clone();
            if (!BlockBeamSpell.this.changePitch) {
                this.startLoc.setPitch(0.0f);
            }
            this.immune = new HashSet<Entity>();
            this.armorStandList = new ArrayList<LivingEntity>();
            this.shootBeam();
        }

        private void shootBeam() {
            if (this.helmet == null) {
                return;
            }
            BlockBeamSpell.this.playSpellEffects(EffectPosition.CASTER, (Entity)this.caster);
            if (BlockBeamSpell.this.beamVertOffset != 0.0f) {
                this.startLoc.setPitch(this.startLoc.getPitch() - BlockBeamSpell.this.beamVertOffset);
            }
            if (BlockBeamSpell.this.beamHorizOffset != 0.0f) {
                this.startLoc.setYaw(this.startLoc.getYaw() + BlockBeamSpell.this.beamHorizOffset);
            }
            Vector startDir = this.target == null ? this.startLoc.getDirection().normalize() : this.target.getLocation().toVector().subtract(this.startLoc.clone().toVector()).normalize();
            Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
            this.startLoc.add(horizOffset.multiply(BlockBeamSpell.this.relativeOffset.getZ())).getBlock().getLocation();
            this.startLoc.add(this.startLoc.getDirection().clone().multiply(BlockBeamSpell.this.relativeOffset.getX()));
            this.startLoc.setY(this.startLoc.getY() + BlockBeamSpell.this.relativeOffset.getY());
            this.currentLoc = this.startLoc.clone();
            Location targetLoc = null;
            if (this.target != null) {
                targetLoc = this.target.getLocation().clone();
                startDir = targetLoc.clone().getDirection().normalize();
                horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
                targetLoc.add(horizOffset.multiply(BlockBeamSpell.this.targetRelativeOffset.getZ())).getBlock().getLocation();
                targetLoc.add(targetLoc.getDirection().multiply(BlockBeamSpell.this.targetRelativeOffset.getX()));
                targetLoc.setY(this.target.getLocation().getY() + BlockBeamSpell.this.targetRelativeOffset.getY());
            }
            Vector dir = this.target == null ? this.startLoc.getDirection().multiply(BlockBeamSpell.this.interval) : targetLoc.toVector().subtract(this.startLoc.clone().toVector()).normalize().multiply(BlockBeamSpell.this.interval);
            if (BlockBeamSpell.this.beamVerticalSpread > 0.0f || BlockBeamSpell.this.beamHorizontalSpread > 0.0f) {
                float rx = -1.0f + BlockBeamSpell.this.random.nextFloat() * 2.0f;
                float ry = -1.0f + BlockBeamSpell.this.random.nextFloat() * 2.0f;
                float rz = -1.0f + BlockBeamSpell.this.random.nextFloat() * 2.0f;
                dir.add(new Vector(rx * BlockBeamSpell.this.beamHorizontalSpread, ry * BlockBeamSpell.this.beamVerticalSpread, rz * BlockBeamSpell.this.beamHorizontalSpread));
            }
            BoundingBox box = new BoundingBox(this.currentLoc, BlockBeamSpell.this.hitRadius, BlockBeamSpell.this.verticalHitRadius);
            float d = 0.0f;
            block0: while ((double)d < BlockBeamSpell.this.maxDistance) {
                d += BlockBeamSpell.this.interval;
                this.currentLoc.add(dir);
                if (BlockBeamSpell.this.rotation != 0.0f) {
                    Util.rotateVector(dir, BlockBeamSpell.this.rotation);
                }
                if (BlockBeamSpell.this.gravity != 0.0f) {
                    dir.add(new Vector(0.0f, BlockBeamSpell.this.gravity, 0.0f));
                }
                this.currentLoc.setDirection(dir);
                if (BlockBeamSpell.this.zoneManager.willFizzle(this.currentLoc, (Spell)BlockBeamSpell.this)) break;
                if (BlockBeamSpell.this.isTransparent(this.currentLoc.getBlock())) {
                    BlockBeamSpell.this.playSpellEffects(EffectPosition.DISABLED, this.currentLoc);
                    if (BlockBeamSpell.this.groundSpell != null) {
                        BlockBeamSpell.this.groundSpell.castAtLocation(this.caster, this.currentLoc, this.power);
                    }
                    if (BlockBeamSpell.this.stopOnHitGround) break;
                }
                double pitch = (double)this.currentLoc.getPitch() * Math.PI / 180.0;
                ArmorStand armorStand = !BlockBeamSpell.this.small ? (ArmorStand)this.currentLoc.getWorld().spawn(this.currentLoc.clone().subtract(0.0, 1.7, 0.0), ArmorStand.class) : (ArmorStand)this.currentLoc.getWorld().spawn(this.currentLoc.clone().subtract(0.0, 0.9, 0.0), ArmorStand.class);
                armorStand.setHelmet(this.helmet);
                armorStand.setGravity(false);
                armorStand.setVisible(false);
                armorStand.setCollidable(false);
                armorStand.setInvulnerable(true);
                armorStand.setRemoveWhenFarAway(true);
                armorStand.setHeadPose(new EulerAngle(pitch + (double)BlockBeamSpell.this.rotationX, (double)BlockBeamSpell.this.rotationY, (double)BlockBeamSpell.this.rotationZ));
                armorStand.setMetadata("MSBlockBeam", (MetadataValue)new FixedMetadataValue((Plugin)MagicSpells.getInstance(), (Object)"MSBlockBeam"));
                if (BlockBeamSpell.this.hpFix) {
                    armorStand.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(BlockBeamSpell.this.health);
                    armorStand.setHealth(BlockBeamSpell.this.health);
                }
                if (BlockBeamSpell.this.small) {
                    armorStand.setSmall(BlockBeamSpell.this.small);
                }
                this.armorStandList.add((LivingEntity)armorStand);
                BlockBeamSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.currentLoc);
                box.setCenter(this.currentLoc);
                for (LivingEntity e : this.startLoc.getWorld().getLivingEntities()) {
                    if (e.equals(this.caster) || e.isDead() || this.immune.contains(e) || !box.contains((Entity)e) || BlockBeamSpell.this.validTargetList != null && !BlockBeamSpell.this.validTargetList.canTarget((Entity)e)) continue;
                    SpellTargetEvent event = new SpellTargetEvent(BlockBeamSpell.this, this.caster, e, this.power);
                    EventUtil.call(event);
                    if (event.isCancelled()) continue;
                    LivingEntity entity = event.getTarget();
                    if (BlockBeamSpell.this.hitSpell != null) {
                        if (BlockBeamSpell.this.hitSpell.isTargetedEntitySpell()) {
                            BlockBeamSpell.this.hitSpell.castAtEntity(this.caster, entity, event.getPower());
                        } else if (BlockBeamSpell.this.hitSpell.isTargetedLocationSpell()) {
                            BlockBeamSpell.this.hitSpell.castAtLocation(this.caster, entity.getLocation(), event.getPower());
                        }
                    }
                    BlockBeamSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)entity);
                    BlockBeamSpell.this.playSpellEffectsTrail(this.caster.getLocation(), entity.getLocation());
                    this.immune.add((Entity)e);
                    if (!BlockBeamSpell.this.stopOnHitEntity) continue;
                    break block0;
                }
            }
            if (!BlockBeamSpell.this.zoneManager.willFizzle(this.currentLoc, (Spell)BlockBeamSpell.this) && (double)d >= BlockBeamSpell.this.maxDistance) {
                BlockBeamSpell.this.playSpellEffects(EffectPosition.DELAYED, this.currentLoc);
                if (BlockBeamSpell.this.endSpell != null) {
                    BlockBeamSpell.this.endSpell.castAtLocation(this.caster, this.currentLoc, this.power);
                }
            }
            BlockBeamSpell.this.listSet.add(this.armorStandList);
            MagicSpells.scheduleDelayedTask(() -> {
                for (LivingEntity entity : this.armorStandList) {
                    entity.remove();
                }
                BlockBeamSpell.this.listSet.remove(this.armorStandList);
            }, BlockBeamSpell.this.removeDelay);
        }

        private boolean blockbeamutil(LivingEntity caster, LivingEntity target, float power) {
            double dam = this.calcDamage((Player)caster, BlockBeamSpell.this.damage, power);
            if (caster != null && BlockBeamSpell.this.checkPlugins && dam > 0.0) {
                MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, dam);
                EventUtil.call((Event)event);
                if (event.isCancelled()) {
                    return false;
                }
                if (!BlockBeamSpell.this.avoidDamageModification) {
                    dam = event.getDamage();
                }
            }
            if (dam > 0.0) {
                if (BlockBeamSpell.this.ignoreArmor) {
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
            if (!BlockBeamSpell.this.validTargetList.canTarget(caster, (Entity)target)) {
                return false;
            }
            this.blockbeamutil(caster, target, power);
            BlockBeamSpell.this.playSpellEffects((Entity)caster, (Entity)target);
            return true;
        }

        public boolean castAtEntity(LivingEntity target, float power) {
            if (!BlockBeamSpell.this.validTargetList.canTarget((Entity)target)) {
                return false;
            }
            this.blockbeamutil(null, target, power);
            BlockBeamSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
            return true;
        }

        private double calcDamage(Player caster, double damage, float power) {
            if (BlockBeamSpell.this.eqDamage == null) {
                return damage * (double)power;
            }
            Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, BlockBeamSpell.this.eqDamage));
            BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
            return result.doubleValue() * (double)power;
        }
    }
}
