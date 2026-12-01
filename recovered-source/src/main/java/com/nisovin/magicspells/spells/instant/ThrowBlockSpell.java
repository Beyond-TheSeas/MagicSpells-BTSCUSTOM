/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.FallingBlock
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.TNTPrimed
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityChangeBlockEvent
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.EntityExplodeEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.TNTPrimed;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.util.Vector;

public class ThrowBlockSpell
extends InstantSpell
implements TargetedLocationSpell {
    private Map<Entity, FallingBlockInfo> fallingBlocks;
    private final Material material;
    private final String materialName = this.getConfigString("block-type", "stone");
    private final int tntFuse;
    private final int rotationOffset;
    private final float yOffset;
    private final float velocity;
    private final float verticalAdjustment;
    private final boolean dropItem;
    private final boolean stickyBlocks;
    private final boolean checkPlugins;
    private final boolean removeBlocks;
    private final boolean preventBlocks;
    private final boolean callTargetEvent;
    private final boolean ensureSpellCast;
    private final boolean projectileHasGravity;
    private final boolean applySpellPowerToVelocity;
    private final String spellOnLandName;
    private Subspell spellOnLand;
    private int cleanTask = -1;

    public ThrowBlockSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.materialName.toLowerCase().startsWith("primedtnt:")) {
            String[] split = this.materialName.split(":");
            this.material = null;
            this.tntFuse = Integer.parseInt(split[1]);
        } else {
            this.material = Util.getMaterial(this.materialName);
            this.tntFuse = 0;
        }
        this.rotationOffset = this.getConfigInt("rotation-offset", 0);
        this.yOffset = this.getConfigFloat("y-offset", 0.0f);
        this.velocity = this.getConfigFloat("velocity", 1.0f);
        this.verticalAdjustment = this.getConfigFloat("vertical-adjustment", 0.5f);
        this.dropItem = this.getConfigBoolean("drop-item", false);
        this.stickyBlocks = this.getConfigBoolean("sticky-blocks", false);
        this.checkPlugins = this.getConfigBoolean("check-plugins", true);
        this.removeBlocks = this.getConfigBoolean("remove-blocks", false);
        this.preventBlocks = this.getConfigBoolean("prevent-blocks", false);
        this.callTargetEvent = this.getConfigBoolean("call-target-event", true);
        this.ensureSpellCast = this.getConfigBoolean("ensure-spell-cast", true);
        this.projectileHasGravity = this.getConfigBoolean("gravity", true);
        this.applySpellPowerToVelocity = this.getConfigBoolean("apply-spell-power-to-velocity", false);
        this.spellOnLandName = this.getConfigString("spell-on-land", "");
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.material == null || !this.material.isBlock() && this.tntFuse == 0) {
            MagicSpells.error("ThrowBlockSpell '" + this.internalName + "' has an invalid block-type defined!");
        }
        this.spellOnLand = new Subspell(this.spellOnLandName);
        if (!this.spellOnLand.process() || !this.spellOnLand.isTargetedLocationSpell()) {
            if (!this.spellOnLandName.isEmpty()) {
                MagicSpells.error("ThrowBlockSpell '" + this.internalName + "' has an invalid spell-on-land defined!");
            }
            this.spellOnLand = null;
        }
        if (this.removeBlocks || this.preventBlocks || this.spellOnLand != null || this.ensureSpellCast || this.stickyBlocks) {
            this.fallingBlocks = new HashMap<Entity, FallingBlockInfo>();
            if (this.material != null) {
                this.registerEvents(new ThrowBlockListener(this));
            } else if (this.tntFuse > 0) {
                this.registerEvents(new TntListener());
            }
        }
    }

    @Override
    public void turnOff() {
        if (this.fallingBlocks != null) {
            this.fallingBlocks.clear();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Vector v = this.getVector(livingEntity.getLocation(), power);
            Location l = livingEntity.getEyeLocation().add(v);
            l.add(0.0, (double)this.yOffset, 0.0);
            this.spawnFallingBlock(livingEntity, power, l, v);
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        Vector v = this.getVector(target, power);
        this.spawnFallingBlock(caster, power, target.clone().add(0.0, (double)this.yOffset, 0.0), v);
        this.playSpellEffects(EffectPosition.CASTER, target);
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        Vector v = this.getVector(target, power);
        this.spawnFallingBlock(null, power, target.clone().add(0.0, (double)this.yOffset, 0.0), v);
        this.playSpellEffects(EffectPosition.CASTER, target);
        return true;
    }

    private Vector getVector(Location loc, float power) {
        Vector v = loc.getDirection();
        if (this.verticalAdjustment != 0.0f) {
            v.setY(v.getY() + (double)this.verticalAdjustment);
        }
        if (this.rotationOffset != 0) {
            Util.rotateVector(v, this.rotationOffset);
        }
        v.normalize().multiply(this.velocity);
        if (this.applySpellPowerToVelocity) {
            v.multiply(power);
        }
        return v;
    }

    private void spawnFallingBlock(LivingEntity livingEntity, float power, Location location, Vector velocity) {
        TNTPrimed entity = null;
        FallingBlockInfo info = new FallingBlockInfo(livingEntity, power);
        if (this.material != null) {
            FallingBlock block = location.getWorld().spawnFallingBlock(location, this.material, (byte)0);
            block.setGravity(this.projectileHasGravity);
            this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)block);
            this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, livingEntity.getLocation(), block.getLocation(), (Entity)livingEntity, (Entity)block);
            block.setVelocity(velocity);
            block.setDropItem(this.dropItem);
            if (this.ensureSpellCast || this.stickyBlocks) {
                new ThrowBlockMonitor(block, info);
            }
            entity = block;
        } else if (this.tntFuse > 0) {
            TNTPrimed tnt = (TNTPrimed)location.getWorld().spawn(location, TNTPrimed.class);
            tnt.setGravity(this.projectileHasGravity);
            this.playSpellEffects(EffectPosition.PROJECTILE, (Entity)tnt);
            this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, livingEntity.getLocation(), tnt.getLocation(), (Entity)livingEntity, (Entity)tnt);
            tnt.setFuseTicks(this.tntFuse);
            tnt.setVelocity(velocity);
            entity = tnt;
        }
        if (entity == null) {
            return;
        }
        if (this.fallingBlocks != null) {
            this.fallingBlocks.put((Entity)entity, info);
            if (this.cleanTask < 0) {
                this.startTask();
            }
        }
    }

    private void startTask() {
        this.cleanTask = MagicSpells.scheduleDelayedTask(() -> {
            Iterator<Entity> iter = this.fallingBlocks.keySet().iterator();
            while (iter.hasNext()) {
                TNTPrimed tnt;
                Entity entity = iter.next();
                if (entity instanceof FallingBlock) {
                    Block b;
                    FallingBlock block = (FallingBlock)entity;
                    if (block.isValid()) continue;
                    iter.remove();
                    if (!this.removeBlocks || !this.material.equals((Object)(b = block.getLocation().getBlock()).getType()) && (this.material != Material.ANVIL || b.getType() != Material.ANVIL)) continue;
                    this.playSpellEffects(EffectPosition.BLOCK_DESTRUCTION, block.getLocation());
                    b.setType(Material.AIR);
                    continue;
                }
                if (!(entity instanceof TNTPrimed) || (tnt = (TNTPrimed)entity).isValid() && !tnt.isDead()) continue;
                iter.remove();
            }
            if (this.fallingBlocks.isEmpty()) {
                this.cleanTask = -1;
            } else {
                this.startTask();
            }
        }, 500);
    }

    private static class FallingBlockInfo {
        private final LivingEntity caster;
        private final float power;
        private boolean spellActivated;

        private FallingBlockInfo(LivingEntity caster, float castPower) {
            this.caster = caster;
            this.power = castPower;
            this.spellActivated = false;
        }
    }

    private class TntListener
    implements Listener {
        private TntListener() {
        }

        @EventHandler
        private void onExplode(EntityExplodeEvent event) {
            Entity entity = event.getEntity();
            FallingBlockInfo info = (FallingBlockInfo)ThrowBlockSpell.this.fallingBlocks.get(entity);
            if (info == null) {
                return;
            }
            if (ThrowBlockSpell.this.preventBlocks) {
                event.blockList().clear();
                event.setYield(0.0f);
                event.setCancelled(true);
                event.getEntity().remove();
            }
            if (ThrowBlockSpell.this.spellOnLand != null && !info.spellActivated) {
                if (info.caster != null) {
                    ThrowBlockSpell.this.spellOnLand.castAtLocation(info.caster, entity.getLocation(), info.power);
                } else {
                    ThrowBlockSpell.this.spellOnLand.castAtLocation(null, entity.getLocation(), info.power);
                }
                info.spellActivated = true;
            }
        }
    }

    private class ThrowBlockListener
    implements Listener {
        private final ThrowBlockSpell thisSpell;

        private ThrowBlockListener(ThrowBlockSpell throwBlockSpell2) {
            this.thisSpell = throwBlockSpell2;
        }

        @EventHandler(ignoreCancelled=true)
        private void onDamage(EntityDamageByEntityEvent event) {
            FallingBlockInfo info = ThrowBlockSpell.this.removeBlocks || ThrowBlockSpell.this.preventBlocks ? (FallingBlockInfo)ThrowBlockSpell.this.fallingBlocks.get(event.getDamager()) : (FallingBlockInfo)ThrowBlockSpell.this.fallingBlocks.remove(event.getDamager());
            if (info == null || !(event.getEntity() instanceof LivingEntity)) {
                return;
            }
            LivingEntity entity = (LivingEntity)event.getEntity();
            float power = info.power;
            if (ThrowBlockSpell.this.callTargetEvent && info.caster != null) {
                SpellTargetEvent evt = new SpellTargetEvent(this.thisSpell, info.caster, entity, power);
                EventUtil.call(evt);
                if (evt.isCancelled()) {
                    event.setCancelled(true);
                    return;
                }
                power = evt.getPower();
            }
            double damage = event.getDamage() * (double)power;
            if (ThrowBlockSpell.this.checkPlugins && info.caster != null) {
                MagicSpellsEntityDamageByEntityEvent evt = new MagicSpellsEntityDamageByEntityEvent((Entity)info.caster, (Entity)entity, EntityDamageEvent.DamageCause.ENTITY_ATTACK, damage);
                EventUtil.call((Event)evt);
                if (evt.isCancelled()) {
                    event.setCancelled(true);
                    return;
                }
            }
            event.setDamage(damage);
            if (ThrowBlockSpell.this.spellOnLand != null && !info.spellActivated) {
                if (info.caster != null) {
                    ThrowBlockSpell.this.spellOnLand.castAtLocation(info.caster, entity.getLocation(), power);
                } else {
                    ThrowBlockSpell.this.spellOnLand.castAtLocation(null, entity.getLocation(), power);
                }
                info.spellActivated = true;
            }
        }

        @EventHandler(ignoreCancelled=true)
        private void onBlockLand(EntityChangeBlockEvent event) {
            if (!ThrowBlockSpell.this.preventBlocks && ThrowBlockSpell.this.spellOnLand == null) {
                return;
            }
            FallingBlockInfo info = (FallingBlockInfo)ThrowBlockSpell.this.fallingBlocks.get(event.getEntity());
            if (info == null) {
                return;
            }
            if (ThrowBlockSpell.this.preventBlocks) {
                event.getEntity().remove();
                event.setCancelled(true);
            }
            if (ThrowBlockSpell.this.spellOnLand != null && !info.spellActivated) {
                if (info.caster != null) {
                    ThrowBlockSpell.this.spellOnLand.castAtLocation(info.caster, event.getBlock().getLocation().add(0.5, 0.5, 0.5), info.power);
                } else {
                    ThrowBlockSpell.this.spellOnLand.castAtLocation(null, event.getBlock().getLocation().add(0.5, 0.5, 0.5), info.power);
                }
                info.spellActivated = true;
            }
        }
    }

    private class ThrowBlockMonitor
    implements Runnable {
        private final FallingBlock block;
        private final FallingBlockInfo info;
        private final int task;
        private int counter = 0;

        private ThrowBlockMonitor(FallingBlock fallingBlock, FallingBlockInfo fallingBlockInfo) {
            this.block = fallingBlock;
            this.info = fallingBlockInfo;
            this.task = MagicSpells.scheduleRepeatingTask(this, 20, 1);
        }

        @Override
        public void run() {
            if (ThrowBlockSpell.this.stickyBlocks && !this.block.isDead() && this.block.getVelocity().lengthSquared() < 0.01) {
                Block b;
                if (!ThrowBlockSpell.this.preventBlocks && (b = this.block.getLocation().getBlock()).getType() == Material.AIR) {
                    BlockUtils.setBlockFromFallingBlock(b, this.block, true);
                }
                if (!this.info.spellActivated && ThrowBlockSpell.this.spellOnLand != null) {
                    if (this.info.caster != null) {
                        ThrowBlockSpell.this.spellOnLand.castAtLocation(this.info.caster, this.block.getLocation(), this.info.power);
                    } else {
                        ThrowBlockSpell.this.spellOnLand.castAtLocation(null, this.block.getLocation(), this.info.power);
                    }
                    this.info.spellActivated = true;
                }
                this.block.remove();
            }
            if (ThrowBlockSpell.this.ensureSpellCast && this.block.isDead()) {
                if (!this.info.spellActivated && ThrowBlockSpell.this.spellOnLand != null) {
                    if (this.info.caster != null) {
                        ThrowBlockSpell.this.spellOnLand.castAtLocation(this.info.caster, this.block.getLocation(), this.info.power);
                    } else {
                        ThrowBlockSpell.this.spellOnLand.castAtLocation(null, this.block.getLocation(), this.info.power);
                    }
                }
                this.info.spellActivated = true;
                MagicSpells.cancelTask(this.task);
            }
            if (this.counter++ > 1500) {
                MagicSpells.cancelTask(this.task);
            }
        }
    }
}

