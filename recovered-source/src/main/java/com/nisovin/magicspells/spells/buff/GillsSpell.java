/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Material
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;

public class GillsSpell
extends BuffSpell {
    private final Map<UUID, ItemStack> fishes;
    private final String headMaterialName = this.getConfigString("head-block", "GLASS");
    private Material headMaterial = Util.getMaterial(this.headMaterialName);
    private final boolean headEffect;
    private final boolean refillAirBar;

    public GillsSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.headMaterial == null || !this.headMaterial.isBlock()) {
            this.headMaterial = null;
            if (!this.headMaterialName.isEmpty()) {
                MagicSpells.error("GillsSpell " + this.internalName + " has a wrong head-block defined! '" + this.headMaterialName + "'");
            }
        }
        this.headEffect = this.getConfigBoolean("head-effect", true);
        this.refillAirBar = this.getConfigBoolean("refill-air-bar", true);
        this.fishes = new HashMap<UUID, ItemStack>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        if (this.headEffect && this.headMaterial != null) {
            EntityEquipment equipment = entity.getEquipment();
            ItemStack helmet = equipment.getHelmet();
            this.fishes.put(entity.getUniqueId(), helmet);
            equipment.setHelmet(new ItemStack(this.headMaterial));
            return true;
        }
        this.fishes.put(entity.getUniqueId(), null);
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.fishes.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        if (this.headEffect && this.headMaterial != null) {
            EntityEquipment equipment = entity.getEquipment();
            equipment.setHelmet(this.fishes.get(entity.getUniqueId()));
        }
        this.fishes.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        if (this.headEffect && this.headMaterial != null) {
            for (UUID id : this.fishes.keySet()) {
                LivingEntity livingEntity;
                Entity entity = Bukkit.getEntity((UUID)id);
                if (!(entity instanceof LivingEntity) || !(livingEntity = (LivingEntity)entity).isValid()) continue;
                EntityEquipment equipment = livingEntity.getEquipment();
                equipment.setHelmet(this.fishes.get(id));
            }
        }
        this.fishes.clear();
    }

    @EventHandler(ignoreCancelled=true)
    public void onEntityDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        if (event.getCause() != EntityDamageEvent.DamageCause.DROWNING) {
            return;
        }
        LivingEntity livingEntity = (LivingEntity)entity;
        if (!this.isActive(livingEntity)) {
            return;
        }
        if (this.isExpired(livingEntity)) {
            this.turnOff(livingEntity);
            return;
        }
        event.setCancelled(true);
        this.addUseAndChargeCost(livingEntity);
        if (this.refillAirBar) {
            livingEntity.setRemainingAir(livingEntity.getMaximumAir());
        }
    }
}

