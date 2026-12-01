/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.player.PlayerArmorStandManipulateEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.util.EulerAngle
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.EntityData;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.util.EulerAngle;

public class ArmorStandSpell
extends BuffSpell {
    public static final String ENTITY_TAG = "MS_ARMOR_STAND";
    private final Map<UUID, ArmorStand> armorStands = new HashMap<UUID, ArmorStand>();
    private final boolean rotateRightArm = this.getConfigBoolean("properties.rotate-right-arm", false);
    private final double relativeX = this.getConfigDouble("relative-x", 0.0);
    private final double relativeY = this.getConfigDouble("relative-y", 0.0);
    private final double relativeZ = this.getConfigDouble("relative-z", 0.0);
    private final int trackerTaskId;

    public ArmorStandSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.trackerTaskId = MagicSpells.scheduleRepeatingTask(new ArmorStandTracker(), 1, 1);
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        String strMagicItem;
        MagicItem magicItem;
        EntityData entityData = new EntityData(this.getConfigSection("properties"), entity instanceof Player ? (Player)entity : null);
        entityData.setEntityType(EntityType.ARMOR_STAND);
        ArmorStand armorStand = (ArmorStand)entityData.spawn(this.calculateLoc(entity));
        if (this.rotateRightArm) {
            armorStand.setRightArmPose(new EulerAngle(Math.toRadians(entity.getLocation().getPitch()), armorStand.getRightArmPose().getY(), 0.0));
        }
        String customName = this.getConfigString("properties.custom-name", "");
        boolean customNameVisible = this.getConfigBoolean("properties.custom-name-visible", false);
        ArrayList<String> scoreboardTags = new ArrayList<String>();
        String scoreboardTagsString = this.getConfigString("properties.scoreboard-tags", "");
        if (!scoreboardTagsString.isEmpty()) {
            for (String s : scoreboardTagsString.split(",")) {
                if (s.isEmpty()) continue;
                scoreboardTags.add(s);
            }
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = this.getConfigString("properties.head", ""))) != null) {
            armorStand.setHelmet(magicItem.getItemStack());
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = this.getConfigString("properties.chestplate", ""))) != null) {
            armorStand.setChestplate(magicItem.getItemStack());
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = this.getConfigString("properties.leggings", ""))) != null) {
            armorStand.setLeggings(magicItem.getItemStack());
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = this.getConfigString("properties.boots", ""))) != null) {
            armorStand.setBoots(magicItem.getItemStack());
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = this.getConfigString("properties.mainhand", ""))) != null) {
            armorStand.setItemInHand(magicItem.getItemStack());
        }
        armorStand.addScoreboardTag(ENTITY_TAG);
        for (String scoreboardTag : scoreboardTags) {
            armorStand.addScoreboardTag(scoreboardTag);
        }
        armorStand.setCustomName(customName);
        armorStand.setCustomNameVisible(customNameVisible);
        armorStand.setGravity(false);
        armorStand.setSilent(true);
        this.armorStands.put(entity.getUniqueId(), armorStand);
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.armorStands.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        ArmorStand armorStand = this.armorStands.get(entity.getUniqueId());
        if (armorStand == null) {
            return;
        }
        armorStand.remove();
        this.armorStands.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        MagicSpells.cancelTask(this.trackerTaskId);
        Util.forEachValueOrdered(this.armorStands, Entity::remove);
        this.armorStands.clear();
    }

    @EventHandler
    public void onArmorstandInteract(PlayerArmorStandManipulateEvent e) {
        if (e.getRightClicked().getScoreboardTags().contains(ENTITY_TAG)) {
            e.setCancelled(true);
        }
    }

    private Location calculateLoc(LivingEntity entity) {
        Location entityLocation = entity.getLocation();
        double yawRad = Math.toRadians(entityLocation.getYaw());
        double x = this.relativeX * Math.cos(yawRad) - this.relativeY * Math.sin(yawRad);
        double z = this.relativeZ * Math.sin(yawRad) + this.relativeY * Math.cos(yawRad);
        return entityLocation.add(x, this.relativeY, z);
    }

    private class ArmorStandTracker
    implements Runnable {
        @Override
        public void run() {
            Iterator<Map.Entry<UUID, ArmorStand>> iterator = ArmorStandSpell.this.armorStands.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<UUID, ArmorStand> entry = iterator.next();
                Entity entity = Bukkit.getEntity((UUID)entry.getKey());
                ArmorStand armorStand = entry.getValue();
                if (!(entity instanceof LivingEntity) || !entity.isValid() || armorStand == null || !armorStand.isValid()) {
                    if (armorStand != null && armorStand.isValid()) {
                        armorStand.remove();
                    }
                    iterator.remove();
                    continue;
                }
                LivingEntity livingEntity = (LivingEntity)entity;
                Location newLocation = ArmorStandSpell.this.calculateLoc(livingEntity);
                boolean moved = !newLocation.getBlock().getLocation().equals((Object)armorStand.getLocation().getBlock().getLocation());
                armorStand.teleport(newLocation);
                if (ArmorStandSpell.this.rotateRightArm) {
                    armorStand.setRightArmPose(new EulerAngle(Math.toRadians(livingEntity.getLocation().getPitch()), armorStand.getRightArmPose().getY(), 0.0));
                }
                if (moved) {
                    ArmorStandSpell.this.addUseAndChargeCost(livingEntity);
                }
            }
        }
    }
}
