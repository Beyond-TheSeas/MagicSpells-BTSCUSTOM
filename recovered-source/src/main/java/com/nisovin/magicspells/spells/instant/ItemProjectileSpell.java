/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.EntityEffect
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Item
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.inventory.ItemStack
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
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.EntityEffect;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public class ItemProjectileSpell
extends InstantSpell
implements TargetedLocationSpell {
    private final List<Item> itemList = new ArrayList<Item>();
    private ItemStack item;
    private final int spellDelay;
    private final int pickupDelay;
    private final int removeDelay;
    private final int tickInterval;
    private final int spellInterval;
    private final int itemNameDelay;
    private final int specialEffectInterval;
    private final float speed;
    private final float yOffset;
    private final float hitRadius;
    private final float vertSpeed;
    private final float vertHitRadius;
    private final float rotationOffset;
    private boolean vertSpeedUsed;
    private final boolean stopOnHitGround;
    private final boolean stopOnHitEntity;
    private final boolean projectileHasGravity;
    private final Vector relativeOffset;
    private final String itemName;
    private final String spellOnTickName;
    private final String spellOnDelayName;
    private final String spellOnHitEntityName;
    private final String spellOnHitGroundName;
    private Subspell spellOnTick;
    private Subspell spellOnDelay;
    private Subspell spellOnHitEntity;
    private Subspell spellOnHitGround;
    private final double damage;
    private final String eqDamage;
    private final boolean ignoreArmor;
    private final boolean checkPlugins;
    private final boolean avoidDamageModification;
    private NoMagicZoneManager zoneManager;

    public ItemProjectileSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        MagicItem magicItem = MagicItems.getMagicItemFromString(this.getConfigString("item", "iron_sword"));
        if (magicItem != null) {
            this.item = magicItem.getItemStack();
        }
        this.spellDelay = this.getConfigInt("spell-delay", 40);
        this.pickupDelay = this.getConfigInt("pickup-delay", 100);
        this.removeDelay = this.getConfigInt("remove-delay", 100);
        this.tickInterval = this.getConfigInt("tick-interval", 1);
        this.spellInterval = this.getConfigInt("spell-interval", 2);
        this.itemNameDelay = this.getConfigInt("item-name-delay", 10);
        this.specialEffectInterval = this.getConfigInt("special-effect-interval", 2);
        this.speed = this.getConfigFloat("speed", 1.0f);
        this.yOffset = this.getConfigFloat("y-offset", 0.0f);
        this.hitRadius = this.getConfigFloat("hit-radius", 1.0f);
        this.vertSpeed = this.getConfigFloat("vert-speed", 0.0f);
        this.vertHitRadius = this.getConfigFloat("vertical-hit-radius", 1.5f);
        this.rotationOffset = this.getConfigFloat("rotation-offset", 0.0f);
        if (this.vertSpeed != 0.0f) {
            this.vertSpeedUsed = true;
        }
        this.stopOnHitGround = this.getConfigBoolean("stop-on-hit-ground", true);
        this.stopOnHitEntity = this.getConfigBoolean("stop-on-hit-entity", true);
        this.projectileHasGravity = this.getConfigBoolean("gravity", true);
        this.relativeOffset = this.getConfigVector("relative-offset", "0,0,0");
        if (this.yOffset != 0.0f) {
            this.relativeOffset.setY(this.yOffset);
        }
        this.itemName = Util.colorize(this.getConfigString("item-name", ""));
        this.spellOnTickName = this.getConfigString("spell-on-tick", "");
        this.spellOnDelayName = this.getConfigString("spell-on-delay", "");
        this.spellOnHitEntityName = this.getConfigString("spell-on-hit-entity", "");
        this.spellOnHitGroundName = this.getConfigString("spell-on-hit-ground", "");
        this.ignoreArmor = this.getConfigBoolean("ignore-armor", false);
        this.damage = this.getConfigFloat("damage", 0.0f);
        this.eqDamage = this.getConfigString("eqDamage", null);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.avoidDamageModification = this.getConfigBoolean("avoid-damage-modification", false);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellOnTick = new Subspell(this.spellOnTickName);
        if (!this.spellOnTick.process()) {
            if (!this.spellOnTickName.isEmpty()) {
                MagicSpells.error("ItemProjectileSpell '" + this.internalName + "' has an invalid spell-on-tick defined!");
            }
            this.spellOnTick = null;
        }
        this.spellOnDelay = new Subspell(this.spellOnDelayName);
        if (!this.spellOnDelay.process()) {
            if (!this.spellOnDelayName.isEmpty()) {
                MagicSpells.error("ItemProjectileSpell '" + this.internalName + "' has an invalid spell-on-delay defined!");
            }
            this.spellOnDelay = null;
        }
        this.spellOnHitEntity = new Subspell(this.spellOnHitEntityName);
        if (!this.spellOnHitEntity.process()) {
            if (!this.spellOnHitEntityName.isEmpty()) {
                MagicSpells.error("ItemProjectileSpell '" + this.internalName + "' has an invalid spell-on-hit-entity defined!");
            }
            this.spellOnHitEntity = null;
        }
        this.spellOnHitGround = new Subspell(this.spellOnHitGroundName);
        if (!this.spellOnHitGround.process()) {
            if (!this.spellOnHitGroundName.isEmpty()) {
                MagicSpells.error("ItemProjectileSpell '" + this.internalName + "' has an invalid spell-on-hit-ground defined!");
            }
            this.spellOnHitGround = null;
        }
        this.zoneManager = MagicSpells.getNoMagicZoneManager();
    }

    @Override
    public void turnOff() {
        for (Item item : this.itemList) {
            item.remove();
        }
        this.itemList.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            new ItemProjectile(livingEntity, livingEntity.getLocation(), power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity livingEntity, Location target, float power) {
        new ItemProjectile(livingEntity, target, power);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        return false;
    }

    private class ItemProjectile
    implements Runnable {
        private final LivingEntity caster;
        private final Item entity;
        private final Vector velocity;
        private final Location startLocation;
        private Location currentLocation;
        private final float power;
        private boolean landed = false;
        private boolean groundSpellCasted = false;
        private final int taskId;
        private int count = 0;

        private ItemProjectile(LivingEntity caster, Location from, float power) {
            this.caster = caster;
            this.power = power;
            this.startLocation = from.clone();
            Vector startDirection = from.getDirection().normalize();
            Vector horizOffset = new Vector(-startDirection.getZ(), 0.0, startDirection.getX()).normalize();
            this.startLocation.add(horizOffset.multiply(ItemProjectileSpell.this.relativeOffset.getZ())).getBlock().getLocation();
            this.startLocation.add(this.startLocation.getDirection().multiply(ItemProjectileSpell.this.relativeOffset.getX()));
            this.startLocation.setY(this.startLocation.getY() + ItemProjectileSpell.this.relativeOffset.getY());
            this.currentLocation = this.startLocation.clone();
            this.velocity = ItemProjectileSpell.this.vertSpeedUsed ? from.getDirection().setY(0).multiply(ItemProjectileSpell.this.speed).setY(ItemProjectileSpell.this.vertSpeed) : from.getDirection().multiply(ItemProjectileSpell.this.speed);
            Util.rotateVector(this.velocity, ItemProjectileSpell.this.rotationOffset);
            this.entity = from.getWorld().dropItem(this.startLocation, ItemProjectileSpell.this.item.clone());
            this.entity.setGravity(ItemProjectileSpell.this.projectileHasGravity);
            this.entity.setPickupDelay(ItemProjectileSpell.this.pickupDelay);
            this.entity.setVelocity(this.velocity);
            ItemProjectileSpell.this.itemList.add(this.entity);
            ItemProjectileSpell.this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
            ItemProjectileSpell.this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)this.entity);
            ItemProjectileSpell.this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, from, this.entity.getLocation(), (Entity)caster, (Entity)this.entity);
            this.taskId = MagicSpells.scheduleRepeatingTask(this, ItemProjectileSpell.this.tickInterval, ItemProjectileSpell.this.tickInterval);
            MagicSpells.scheduleDelayedTask(() -> {
                this.entity.setCustomName(ItemProjectileSpell.this.itemName);
                this.entity.setCustomNameVisible(true);
            }, ItemProjectileSpell.this.itemNameDelay);
            MagicSpells.scheduleDelayedTask(this::stop, ItemProjectileSpell.this.removeDelay);
        }

        @Override
        public void run() {
            if (this.entity == null || !this.entity.isValid() || this.entity.isDead()) {
                this.stop();
                return;
            }
            ++this.count;
            this.currentLocation = this.entity.getLocation();
            this.currentLocation.setDirection(this.entity.getVelocity());
            if (ItemProjectileSpell.this.specialEffectInterval > 0 && this.count % ItemProjectileSpell.this.specialEffectInterval == 0) {
                ItemProjectileSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.currentLocation);
            }
            if (ItemProjectileSpell.this.zoneManager.willFizzle(this.currentLocation, (Spell)ItemProjectileSpell.this)) {
                this.stop();
                return;
            }
            if (this.count % ItemProjectileSpell.this.spellInterval == 0 && ItemProjectileSpell.this.spellOnTick != null && ItemProjectileSpell.this.spellOnTick.isTargetedLocationSpell()) {
                ItemProjectileSpell.this.spellOnTick.castAtLocation(this.caster, this.currentLocation.clone(), this.power);
            }
            for (Entity e : this.entity.getNearbyEntities((double)ItemProjectileSpell.this.hitRadius, (double)ItemProjectileSpell.this.vertHitRadius, (double)ItemProjectileSpell.this.hitRadius)) {
                if (!(e instanceof LivingEntity) || !ItemProjectileSpell.this.validTargetList.canTarget(this.caster, e)) continue;
                SpellTargetEvent event = new SpellTargetEvent(ItemProjectileSpell.this, this.caster, (LivingEntity)e, this.power);
                EventUtil.call(event);
                if (event.isCancelled()) continue;
                ItemProjectileSpell.this.playSpellEffects(EffectPosition.TARGET, e);
                if (ItemProjectileSpell.this.spellOnHitEntity != null) {
                    ItemProjectileSpell.this.spellOnHitEntity.castAtEntity(this.caster, (LivingEntity)e, event.getPower());
                }
                if (ItemProjectileSpell.this.stopOnHitEntity) {
                    this.stop();
                }
                return;
            }
            if (this.entity.isOnGround()) {
                if (ItemProjectileSpell.this.spellOnHitGround != null && !this.groundSpellCasted) {
                    ItemProjectileSpell.this.spellOnHitGround.castAtLocation(this.caster, this.entity.getLocation(), this.power);
                    this.groundSpellCasted = true;
                }
                if (ItemProjectileSpell.this.stopOnHitGround) {
                    this.stop();
                    return;
                }
                if (!this.landed) {
                    MagicSpells.scheduleDelayedTask(() -> {
                        if (ItemProjectileSpell.this.spellOnDelay != null) {
                            ItemProjectileSpell.this.spellOnDelay.castAtLocation(this.caster, this.entity.getLocation(), this.power);
                        }
                        this.stop();
                    }, ItemProjectileSpell.this.spellDelay);
                }
                this.landed = true;
            }
        }

        private void stop() {
            boolean existed = ItemProjectileSpell.this.itemList.remove(this.entity);
            if (existed) {
                ItemProjectileSpell.this.playSpellEffects(EffectPosition.DELAYED, this.entity.getLocation());
            }
            this.entity.remove();
            MagicSpells.cancelTask(this.taskId);
        }

        private boolean itemprojectileutil(LivingEntity caster, LivingEntity target, float power) {
            double dam = this.calcDamage((Player)caster, ItemProjectileSpell.this.damage, power);
            if (caster != null && ItemProjectileSpell.this.checkPlugins && dam > 0.0) {
                MagicSpellsEntityDamageByEntityEvent event = new MagicSpellsEntityDamageByEntityEvent((Entity)caster, (Entity)target, EntityDamageEvent.DamageCause.ENTITY_ATTACK, dam);
                EventUtil.call((Event)event);
                if (event.isCancelled()) {
                    return false;
                }
                if (!ItemProjectileSpell.this.avoidDamageModification) {
                    dam = event.getDamage();
                }
            }
            if (dam > 0.0) {
                if (ItemProjectileSpell.this.ignoreArmor) {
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
            if (!ItemProjectileSpell.this.validTargetList.canTarget(caster, (Entity)target)) {
                return false;
            }
            this.itemprojectileutil(caster, target, power);
            ItemProjectileSpell.this.playSpellEffects((Entity)caster, (Entity)target);
            return true;
        }

        public boolean castAtEntity(LivingEntity target, float power) {
            if (!ItemProjectileSpell.this.validTargetList.canTarget((Entity)target)) {
                return false;
            }
            this.itemprojectileutil(null, target, power);
            ItemProjectileSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
            return true;
        }

        private double calcDamage(Player caster, double damage, float power) {
            if (ItemProjectileSpell.this.eqDamage == null) {
                return damage * (double)power;
            }
            Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements(caster, ItemProjectileSpell.this.eqDamage));
            BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
            return result.doubleValue() * (double)power;
        }
    }
}
