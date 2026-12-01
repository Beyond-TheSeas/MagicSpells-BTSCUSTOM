/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.GameMode
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.AnimalTamer
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Enderman
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.Tameable
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDeathEvent
 *  org.bukkit.event.entity.EntityTargetEvent
 *  org.bukkit.event.player.PlayerArmorStandManipulateEvent
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.EntityData;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.nisovin.magicspells.util.managers.AttributeManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Set;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AnimalTamer;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Enderman;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Tameable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class SpawnEntitySpell
extends TargetedSpell
implements TargetedLocationSpell,
TargetedEntityFromLocationSpell,
Listener {
    private final List<LivingEntity> entities;
    private EntityData entityData;
    private ItemStack mainHandItem;
    private ItemStack offHandItem;
    private ItemStack helmet;
    private ItemStack chestplate;
    private ItemStack leggings;
    private ItemStack boots;
    private final float mainHandItemDropChance;
    private final float offHandItemDropChance;
    private final float helmetDropChance;
    private final float chestplateDropChance;
    private final float leggingsDropChance;
    private final float bootsDropChance;
    private final float yOffset;
    private final int duration;
    private final int fireTicks;
    private final int targetInterval;
    private final double targetRange;
    private final double retargetRange;
    private final String location;
    private String nameplateText;
    private final String scoreboardTags;
    private final boolean noAI;
    private final boolean gravity;
    private final boolean removeAI;
    private final boolean removeMob;
    private final boolean useCasterName;
    private final boolean addLookAtPlayerAI;
    private final boolean allowSpawnInMidair;
    private final boolean nameplateFormatting;
    private Subspell attackSpell;
    private final String attackSpellName;
    private List<PotionEffect> potionEffects;
    private Set<AttributeManager.AttributeInfo> attributes;
    private final Random random = new Random();

    public SpawnEntitySpell(MagicConfig config, String spellName) {
        super(config, spellName);
        List<String> list;
        MagicItem magicBootsItem;
        MagicItem magicLeggingsItem;
        MagicItem magicChestplateItem;
        MagicItem magicHelmetItem;
        MagicItem magicOffHandItem;
        MagicItem magicMainHandItem;
        this.entities = new ArrayList<LivingEntity>();
        ConfigurationSection entitySection = this.getConfigSection("entity");
        if (entitySection != null) {
            this.entityData = new EntityData(entitySection, null);
        }
        if ((magicMainHandItem = MagicItems.getMagicItemFromString(this.getConfigString("main-hand", ""))) != null) {
            this.mainHandItem = magicMainHandItem.getItemStack();
            if (this.mainHandItem != null && BlockUtils.isAir(this.mainHandItem.getType())) {
                this.mainHandItem = null;
            }
        }
        if ((magicOffHandItem = MagicItems.getMagicItemFromString(this.getConfigString("off-hand", ""))) != null) {
            this.offHandItem = magicOffHandItem.getItemStack();
            if (this.offHandItem != null && BlockUtils.isAir(this.offHandItem.getType())) {
                this.offHandItem = null;
            }
        }
        if ((magicHelmetItem = MagicItems.getMagicItemFromString(this.getConfigString("helmet", ""))) != null) {
            this.helmet = magicHelmetItem.getItemStack();
            if (this.helmet != null && BlockUtils.isAir(this.helmet.getType())) {
                this.helmet = null;
            }
        }
        if ((magicChestplateItem = MagicItems.getMagicItemFromString(this.getConfigString("chestplate", ""))) != null) {
            this.chestplate = magicChestplateItem.getItemStack();
            if (this.chestplate != null && BlockUtils.isAir(this.chestplate.getType())) {
                this.chestplate = null;
            }
        }
        if ((magicLeggingsItem = MagicItems.getMagicItemFromString(this.getConfigString("leggings", ""))) != null) {
            this.leggings = magicLeggingsItem.getItemStack();
            if (this.leggings != null && BlockUtils.isAir(this.leggings.getType())) {
                this.leggings = null;
            }
        }
        if ((magicBootsItem = MagicItems.getMagicItemFromString(this.getConfigString("boots", ""))) != null) {
            this.boots = magicBootsItem.getItemStack();
            if (this.boots != null && BlockUtils.isAir(this.boots.getType())) {
                this.boots = null;
            }
        }
        if (this.mainHandItem != null) {
            this.mainHandItem.setAmount(1);
        }
        if (this.offHandItem != null) {
            this.offHandItem.setAmount(1);
        }
        if (this.helmet != null) {
            this.helmet.setAmount(1);
        }
        if (this.chestplate != null) {
            this.chestplate.setAmount(1);
        }
        if (this.leggings != null) {
            this.leggings.setAmount(1);
        }
        if (this.boots != null) {
            this.boots.setAmount(1);
        }
        this.mainHandItemDropChance = this.getConfigFloat("main-hand-drop-chance", 0.0f) / 100.0f;
        this.offHandItemDropChance = this.getConfigFloat("off-hand-drop-chance", 0.0f) / 100.0f;
        this.helmetDropChance = this.getConfigFloat("helmet-drop-chance", 0.0f) / 100.0f;
        this.chestplateDropChance = this.getConfigFloat("chestplate-drop-chance", 0.0f) / 100.0f;
        this.leggingsDropChance = this.getConfigFloat("leggings-drop-chance", 0.0f) / 100.0f;
        this.bootsDropChance = this.getConfigFloat("boots-drop-chance", 0.0f) / 100.0f;
        this.yOffset = this.getConfigFloat("y-offset", 0.1f);
        this.duration = this.getConfigInt("duration", 0);
        this.fireTicks = this.getConfigInt("fire-ticks", 0);
        this.targetInterval = this.getConfigInt("target-interval", -1);
        this.targetRange = this.getConfigDouble("target-range", 20.0);
        this.retargetRange = this.getConfigDouble("retarget-range", 50.0);
        this.location = this.getConfigString("location", "target");
        this.nameplateText = this.getConfigString("nameplate-text", "");
        this.scoreboardTags = this.getConfigString("scoreboard-tags", "");
        this.noAI = this.getConfigBoolean("no-ai", false);
        this.gravity = this.getConfigBoolean("gravity", true);
        this.removeAI = this.getConfigBoolean("remove-ai", false);
        this.removeMob = this.getConfigBoolean("remove-mob", true);
        this.useCasterName = this.getConfigBoolean("use-caster-name", false);
        this.addLookAtPlayerAI = this.getConfigBoolean("add-look-at-player-ai", false);
        this.allowSpawnInMidair = this.getConfigBoolean("allow-spawn-in-midair", false);
        this.nameplateFormatting = this.getConfigBoolean("nameplate-formatting", false);
        if (this.nameplateFormatting) {
            this.nameplateText = Util.colorize(this.nameplateText);
        }
        this.attackSpellName = this.getConfigString("attack-spell", "");
        List<String> attributeList = this.getConfigStringList("attributes", null);
        if (attributeList != null && !attributeList.isEmpty()) {
            this.attributes = MagicSpells.getAttributeManager().getAttributes(attributeList);
        }
        if ((list = this.getConfigStringList("potion-effects", null)) != null && !list.isEmpty()) {
            this.potionEffects = new ArrayList<PotionEffect>();
            for (String data : list) {
                String[] split = data.split(" ");
                try {
                    PotionEffectType type = Util.getPotionEffectType(split[0]);
                    if (type == null) {
                        throw new Exception("");
                    }
                    int duration = 600;
                    if (split.length > 1) {
                        duration = Integer.parseInt(split[1]);
                    }
                    int strength = 0;
                    if (split.length > 2) {
                        strength = Integer.parseInt(split[2]);
                    }
                    boolean ambient = split.length > 3 && split[3].equalsIgnoreCase("ambient");
                    this.potionEffects.add(new PotionEffect(type, duration, strength, ambient));
                }
                catch (Exception e) {
                    MagicSpells.error("SpawnMonsterSpell '" + spellName + "' has an invalid potion effect defined: " + data);
                }
            }
        }
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.entityData == null || this.entityData.getEntityType() == null) {
            MagicSpells.error("SpawnEntitySpell '" + this.internalName + "' has an invalid entity defined!");
            this.entityData = null;
        }
        this.attackSpell = new Subspell(this.attackSpellName);
        if (!this.attackSpellName.isEmpty() && !this.attackSpell.process()) {
            MagicSpells.error("SpawnEntitySpell '" + this.internalName + "' has an invalid attack-spell defined!");
            this.attackSpell = null;
        }
    }

    @Override
    public void turnOff() {
        for (LivingEntity entity : this.entities) {
            entity.remove();
        }
        this.entities.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Location loc = null;
            LivingEntity target = null;
            if (this.location.equalsIgnoreCase("focus")) {
                loc = this.getRandomLocationFrom(livingEntity.getLocation(), 3);
                TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
                if (targetInfo == null) {
                    return this.noTarget(livingEntity);
                }
                target = targetInfo.getTarget();
                power = targetInfo.getPower();
            } else if (this.location.equalsIgnoreCase("target")) {
                Block block = this.getTargetedBlock(livingEntity, power);
                if (block != null && block.getType() != Material.AIR) {
                    if (BlockUtils.isPathable(block)) {
                        loc = block.getLocation();
                    } else if (BlockUtils.isPathable(block.getRelative(BlockFace.UP))) {
                        loc = block.getLocation().add(0.0, 1.0, 0.0);
                    }
                }
            } else if (this.location.equalsIgnoreCase("caster")) {
                loc = livingEntity.getLocation();
            } else if (this.location.equalsIgnoreCase("random")) {
                loc = this.getRandomLocationFrom(livingEntity.getLocation(), this.getRange(power));
            } else if (this.location.startsWith("casteroffset:")) {
                String[] split = this.location.split(":");
                float y = Float.parseFloat(split[1]);
                loc = livingEntity.getLocation().add(0.0, (double)y, 0.0);
                loc.setPitch(0.0f);
            }
            if (loc == null) {
                return this.noTarget(livingEntity);
            }
            this.spawnMob(livingEntity, livingEntity.getLocation(), loc, target, power);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtLocation(LivingEntity caster, Location target, float power) {
        if (this.location.equalsIgnoreCase("target")) {
            this.spawnMob(caster, caster.getLocation(), target, null, power);
        } else if (this.location.equalsIgnoreCase("caster")) {
            this.spawnMob(caster, caster.getLocation(), caster.getLocation(), null, power);
        } else if (this.location.equalsIgnoreCase("random")) {
            Location loc = this.getRandomLocationFrom(target, this.getRange(power));
            if (loc != null) {
                this.spawnMob(caster, caster.getLocation(), loc, null, power);
            }
        } else if (this.location.startsWith("offset:")) {
            String[] split = this.location.split(":");
            float y = Float.parseFloat(split[1]);
            Location loc = target.clone().add(0.0, (double)y, 0.0);
            loc.setPitch(0.0f);
            this.spawnMob(caster, caster.getLocation(), loc, null, power);
        }
        return true;
    }

    @Override
    public boolean castAtLocation(Location target, float power) {
        if (this.location.equalsIgnoreCase("target")) {
            this.spawnMob(null, target, target, null, power);
        } else if (this.location.equalsIgnoreCase("caster")) {
            this.spawnMob(null, target, target, null, power);
        } else if (this.location.equalsIgnoreCase("random")) {
            Location loc = this.getRandomLocationFrom(target, this.getRange(power));
            if (loc != null) {
                this.spawnMob(null, target, loc, null, power);
            }
        } else if (this.location.startsWith("offset:")) {
            String[] split = this.location.split(":");
            float y = Float.parseFloat(split[1]);
            Location loc = target.clone().add(0.0, (double)y, 0.0);
            loc.setPitch(0.0f);
            this.spawnMob(null, target, loc, null, power);
        }
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        if (this.location.equals("focus")) {
            this.spawnMob(caster, from, from, target, power);
        } else {
            this.castAtLocation(caster, from, power);
        }
        return true;
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        if (this.location.equals("focus")) {
            this.spawnMob(null, from, from, target, power);
        } else {
            this.castAtLocation(from, power);
        }
        return true;
    }

    private Location getRandomLocationFrom(Location location, int range) {
        World world = location.getWorld();
        for (int attempts = 0; attempts < 10; ++attempts) {
            int z;
            int y;
            int x = location.getBlockX() + this.random.nextInt(range << 1) - range;
            Block block = world.getBlockAt(x, y = location.getBlockY() + 2, z = location.getBlockZ() + this.random.nextInt(range << 1) - range);
            if (block.getType() == Material.WATER || block.getType() == Material.STATIONARY_WATER) {
                return block.getLocation();
            }
            if (!BlockUtils.isPathable(block)) continue;
            if (this.allowSpawnInMidair) {
                return block.getLocation();
            }
            for (int c = 0; c < 5; ++c) {
                Block block2 = block.getRelative(BlockFace.DOWN);
                if (!BlockUtils.isPathable(block2)) {
                    return block.getLocation();
                }
                block = block2;
            }
        }
        return null;
    }

    private void spawnMob(LivingEntity caster, Location source, Location loc, LivingEntity target, float power) {
        if (this.entityData == null || this.entityData.getEntityType() == null) {
            return;
        }
        if (this.entityData.isPlayer()) {
            return;
        }
        loc.setYaw((float)(Math.random() * 360.0));
        LivingEntity entity = (LivingEntity)this.entityData.spawn(loc.add(0.5, (double)this.yOffset, 0.5));
        this.prepMob(caster, (Entity)entity);
        if (this.fireTicks > 0) {
            entity.setFireTicks(this.fireTicks);
        }
        if (this.potionEffects != null) {
            entity.addPotionEffects(this.potionEffects);
        }
        if (this.attributes != null) {
            MagicSpells.getAttributeManager().addEntityAttributes(entity, this.attributes);
        }
        if (this.removeAI) {
            entity.setAI(false);
            if (this.addLookAtPlayerAI) {
                MagicSpells.getVolatileCodeHandler().addAILookAtPlayer(entity, 10);
            }
        }
        if (this.noAI) {
            entity.setAI(false);
        }
        if (target != null) {
            MagicSpells.getVolatileCodeHandler().setTarget(entity, target);
        }
        if (this.targetInterval > 0) {
            new Targeter(caster, entity);
        }
        if (this.attackSpell != null) {
            AttackMonitor monitor = new AttackMonitor(caster, entity, target, power);
            MagicSpells.registerEvents(monitor);
            MagicSpells.scheduleDelayedTask(() -> HandlerList.unregisterAll((Listener)monitor), this.duration > 0 ? this.duration : 12000);
        }
        if (caster != null) {
            this.playSpellEffects((Entity)caster, (Entity)entity);
        } else {
            this.playSpellEffects(source, (Entity)entity);
        }
        this.entities.add(entity);
        if (this.duration > 0) {
            MagicSpells.scheduleDelayedTask(() -> {
                entity.remove();
                this.entities.remove(entity);
            }, this.duration);
        }
    }

    private void prepMob(LivingEntity caster, Entity entity) {
        entity.setGravity(this.gravity);
        if (this.entityData.isTamed() && entity instanceof Tameable && caster != null && caster instanceof Player) {
            ((Tameable)entity).setOwner((AnimalTamer)((Player)caster));
        }
        if (entity instanceof Enderman) {
            if (this.mainHandItem != null && !BlockUtils.isAir(this.mainHandItem.getType())) {
                ((Enderman)entity).setCarriedMaterial(this.mainHandItem.getData());
            }
        } else if (entity instanceof LivingEntity) {
            EntityEquipment entityEquipment = ((LivingEntity)entity).getEquipment();
            if (this.mainHandItem != null && !BlockUtils.isAir(this.mainHandItem.getType())) {
                entityEquipment.setItemInMainHand(this.mainHandItem);
                if (entity.getType() != EntityType.ARMOR_STAND) {
                    entityEquipment.setItemInMainHandDropChance(this.mainHandItemDropChance);
                }
            }
            if (this.offHandItem != null && !BlockUtils.isAir(this.offHandItem.getType())) {
                entityEquipment.setItemInOffHand(this.offHandItem);
                if (entity.getType() != EntityType.ARMOR_STAND) {
                    entityEquipment.setItemInOffHandDropChance(this.offHandItemDropChance);
                }
            }
        }
        EntityEquipment equip = ((LivingEntity)entity).getEquipment();
        equip.setHelmet(this.helmet);
        equip.setChestplate(this.chestplate);
        equip.setLeggings(this.leggings);
        equip.setBoots(this.boots);
        if (!(entity instanceof ArmorStand)) {
            equip.setHelmetDropChance(this.helmetDropChance);
            equip.setChestplateDropChance(this.chestplateDropChance);
            equip.setLeggingsDropChance(this.leggingsDropChance);
            equip.setBootsDropChance(this.bootsDropChance);
        }
        if (this.useCasterName && caster != null) {
            if (caster instanceof Player) {
                entity.setCustomName(((Player)caster).getDisplayName());
            } else {
                entity.setCustomName(caster.getName());
            }
            entity.setCustomNameVisible(true);
        } else if (this.nameplateText != null && !this.nameplateText.isEmpty()) {
            entity.setCustomName(this.nameplateText);
            entity.setCustomNameVisible(true);
        }
        if (entity.getType().equals((Object)EntityType.ARMOR_STAND)) {
            entity.addScoreboardTag("MS_ARMOR_STAND");
        }
        if (!this.scoreboardTags.isEmpty()) {
            for (String s : this.scoreboardTags.split(",")) {
                if (s.isEmpty()) continue;
                entity.addScoreboardTag(s);
            }
        }
    }

    @EventHandler
    private void onEntityDeath(EntityDeathEvent event) {
        LivingEntity entity = event.getEntity();
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        if (!this.entities.contains(entity)) {
            return;
        }
        if (this.removeMob) {
            this.entities.remove(entity);
        }
    }

    @EventHandler
    public void onArmorstandInteract(PlayerArmorStandManipulateEvent e) {
        if (e.getRightClicked().getScoreboardTags().contains("MS_ARMOR_STAND")) {
            e.setCancelled(true);
        }
    }

    private class Targeter
    implements Runnable {
        private final LivingEntity caster;
        private final LivingEntity entity;
        private final int taskId;

        private Targeter(LivingEntity caster, LivingEntity entity) {
            this.caster = caster;
            this.entity = entity;
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 1, SpawnEntitySpell.this.targetInterval);
        }

        @Override
        public void run() {
            if (this.entity.isDead() || !this.entity.isValid()) {
                MagicSpells.cancelTask(this.taskId);
                return;
            }
            List list = this.entity.getNearbyEntities(SpawnEntitySpell.this.targetRange, SpawnEntitySpell.this.targetRange, SpawnEntitySpell.this.targetRange);
            ArrayList<LivingEntity> targetable = new ArrayList<LivingEntity>();
            for (Entity e : list) {
                if (!(e instanceof LivingEntity) || !SpawnEntitySpell.this.validTargetList.canTarget(this.caster, e)) continue;
                targetable.add((LivingEntity)e);
            }
            if (targetable.isEmpty()) {
                return;
            }
            LivingEntity target = (LivingEntity)targetable.get(SpawnEntitySpell.this.random.nextInt(targetable.size()));
            MagicSpells.getVolatileCodeHandler().setTarget(this.entity, target);
        }
    }

    private class AttackMonitor
    implements Listener {
        private final LivingEntity caster;
        private final LivingEntity monster;
        private LivingEntity target;
        private final float power;

        private AttackMonitor(LivingEntity caster, LivingEntity monster, LivingEntity target, float power) {
            this.caster = caster;
            this.monster = monster;
            this.target = target;
            this.power = power;
        }

        @EventHandler(ignoreCancelled=true)
        private void onDamage(EntityDamageByEntityEvent event) {
            if (SpawnEntitySpell.this.attackSpell == null || SpawnEntitySpell.this.attackSpell.getSpell() == null || SpawnEntitySpell.this.attackSpell.getSpell().onCooldown(this.caster)) {
                return;
            }
            Entity damager = event.getDamager();
            if (damager instanceof Projectile && ((Projectile)damager).getShooter() != null && ((Projectile)damager).getShooter() instanceof Entity) {
                damager = (Entity)((Projectile)damager).getShooter();
            }
            if (event.getEntity() instanceof LivingEntity && damager == this.monster) {
                if (SpawnEntitySpell.this.attackSpell.isTargetedEntityFromLocationSpell()) {
                    SpawnEntitySpell.this.attackSpell.castAtEntityFromLocation(this.caster, this.monster.getLocation(), (LivingEntity)event.getEntity(), this.power);
                } else if (SpawnEntitySpell.this.attackSpell.isTargetedEntitySpell()) {
                    SpawnEntitySpell.this.attackSpell.castAtEntity(this.caster, (LivingEntity)event.getEntity(), this.power);
                } else if (SpawnEntitySpell.this.attackSpell.isTargetedLocationSpell()) {
                    SpawnEntitySpell.this.attackSpell.castAtLocation(this.caster, event.getEntity().getLocation(), this.power);
                } else {
                    SpawnEntitySpell.this.attackSpell.cast(this.caster, this.power);
                }
                event.setCancelled(true);
            }
        }

        @EventHandler
        private void onTarget(EntityTargetEvent event) {
            if (event.getEntity() == this.monster && event.getTarget() == this.caster) {
                event.setCancelled(true);
            } else if (event.getTarget() == null) {
                this.retarget(null);
            } else if (this.target != null && event.getTarget() != this.target) {
                event.setTarget((Entity)this.target);
            }
        }

        @EventHandler
        private void onDeath(EntityDeathEvent event) {
            if (event.getEntity() != this.target) {
                return;
            }
            this.target = null;
            this.retarget(event.getEntity());
        }

        private void retarget(LivingEntity ignore) {
            LivingEntity t = null;
            double r = SpawnEntitySpell.this.retargetRange * SpawnEntitySpell.this.retargetRange;
            for (Entity e : this.monster.getNearbyEntities(SpawnEntitySpell.this.retargetRange, SpawnEntitySpell.this.retargetRange, SpawnEntitySpell.this.retargetRange)) {
                int distanceSquared;
                Player p;
                GameMode gamemode;
                if (!(e instanceof LivingEntity) || !SpawnEntitySpell.this.validTargetList.canTarget(this.caster, e) || e == this.caster || e == ignore || e instanceof Player && ((gamemode = (p = (Player)e).getGameMode()) == GameMode.CREATIVE || gamemode == GameMode.SPECTATOR) || !((double)(distanceSquared = (int)this.monster.getLocation().distanceSquared(e.getLocation())) < r)) continue;
                r = distanceSquared;
                t = (LivingEntity)e;
                if (!(r < 25.0)) continue;
                break;
            }
            this.target = t;
            if (t == null) {
                return;
            }
            MagicSpells.getVolatileCodeHandler().setTarget(this.monster, t);
        }
    }
}

