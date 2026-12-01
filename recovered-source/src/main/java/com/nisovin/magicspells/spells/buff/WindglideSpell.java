/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.entity.EntityToggleGlideEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityToggleGlideEvent;
import org.bukkit.util.Vector;

public class WindglideSpell
extends BuffSpell {
    private final Set<UUID> gliders;
    private Subspell glideSpell;
    private Subspell collisionSpell;
    private final String glideSpellName = this.getConfigString("spell", "");
    private final String collisionSpellName = this.getConfigString("collision-spell", "");
    private final boolean cancelOnCollision;
    private final boolean blockCollisionDmg = this.getConfigBoolean("block-collision-dmg", true);
    private int interval;
    private final float height;
    private final float velocity;
    private final GlideMonitor monitor;

    public WindglideSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.cancelOnCollision = this.getConfigBoolean("cancel-on-collision", false);
        this.height = this.getConfigFloat("height", 0.0f);
        this.interval = this.getConfigInt("interval", 4);
        this.velocity = this.getConfigFloat("velocity", 20.0f) / 10.0f;
        if (this.interval <= 0) {
            this.interval = 4;
        }
        this.gliders = new HashSet<UUID>();
        this.monitor = new GlideMonitor();
    }

    @Override
    public void initialize() {
        super.initialize();
        this.glideSpell = new Subspell(this.glideSpellName);
        if (!this.glideSpell.process() || !this.glideSpell.isTargetedLocationSpell()) {
            this.glideSpell = null;
            if (!this.glideSpellName.isEmpty()) {
                MagicSpells.error("WindglideSpell " + this.internalName + " has an invalid spell defined");
            }
        }
        this.collisionSpell = new Subspell(this.collisionSpellName);
        if (!this.collisionSpell.process() || !this.collisionSpell.isTargetedLocationSpell()) {
            this.collisionSpell = null;
            if (!this.collisionSpellName.isEmpty()) {
                MagicSpells.error("WindglideSpell " + this.internalName + " has an invalid collision-spell defined");
            }
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.gliders.add(entity.getUniqueId());
        entity.setGliding(true);
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.gliders.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.gliders.remove(entity.getUniqueId());
        entity.setGliding(false);
    }

    @Override
    protected void turnOff() {
        for (EffectPosition pos : EffectPosition.values()) {
            this.cancelEffectForAllPlayers(pos);
        }
        for (UUID id : this.gliders) {
            Entity entity = Bukkit.getEntity((UUID)id);
            if (entity == null || !(entity instanceof LivingEntity) || !entity.isValid()) continue;
            ((LivingEntity)entity).setGliding(false);
            this.turnOffBuff((LivingEntity)entity);
        }
        this.gliders.clear();
    }

    @EventHandler
    public void onEntityGlide(EntityToggleGlideEvent e) {
        Entity entity = e.getEntity();
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        LivingEntity livingEntity = (LivingEntity)entity;
        if (!this.isActive(livingEntity)) {
            return;
        }
        if (livingEntity.isGliding()) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityCollision(EntityDamageEvent e) {
        if (e.getCause() != EntityDamageEvent.DamageCause.FLY_INTO_WALL) {
            return;
        }
        if (!(e.getEntity() instanceof LivingEntity)) {
            return;
        }
        LivingEntity livingEntity = (LivingEntity)e.getEntity();
        if (!this.isActive(livingEntity)) {
            return;
        }
        if (this.blockCollisionDmg) {
            e.setCancelled(true);
        }
        if (this.cancelOnCollision) {
            this.turnOff(livingEntity);
        }
        if (this.collisionSpell != null) {
            this.collisionSpell.castAtLocation(livingEntity, livingEntity.getLocation(), 1.0f);
        }
    }

    private class GlideMonitor
    implements Runnable {
        private final int taskId;

        private GlideMonitor() {
            this.taskId = MagicSpells.scheduleRepeatingTask(this, WindglideSpell.this.interval, WindglideSpell.this.interval);
        }

        @Override
        public void run() {
            for (UUID id : WindglideSpell.this.gliders) {
                Entity entity = Bukkit.getEntity((UUID)id);
                if (entity == null || !entity.isValid() || !(entity instanceof LivingEntity)) continue;
                Location eLoc = entity.getLocation();
                Vector v = eLoc.getDirection().normalize().multiply(WindglideSpell.this.velocity).add(new Vector(0.0f, WindglideSpell.this.height, 0.0f));
                entity.setVelocity(v);
                if (WindglideSpell.this.glideSpell != null) {
                    WindglideSpell.this.glideSpell.castAtLocation((LivingEntity)entity, eLoc, 1.0f);
                }
                WindglideSpell.this.playSpellEffects(EffectPosition.SPECIAL, eLoc);
                WindglideSpell.this.addUseAndChargeCost((LivingEntity)entity);
            }
        }

        public void stop() {
            MagicSpells.cancelTask(this.taskId);
        }
    }
}

