/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.entity.Creature
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.entity.Zombie
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntityCombustEvent
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDeathEvent
 *  org.bukkit.event.entity.EntityTargetEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.buff;

import catt.snoop.magicspell112.spells.SpellDamageSpell;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetList;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.nisovin.magicspells.util.managers.AttributeManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityCombustEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class MinionSpell
extends BuffSpell {
    private final Map<UUID, LivingEntity> minions;
    private final Map<LivingEntity, UUID> players;
    private final Map<UUID, LivingEntity> targets;
    private final Random random = new Random();
    private final ValidTargetList minionTargetList;
    private final EntityType[] creatureTypes;
    private final int[] chances;
    private final boolean powerAffectsHealth;
    private final boolean preventCombust;
    private final boolean gravity;
    private final boolean baby;
    private final double powerHealthFactor;
    private final double maxHealth;
    private final double health;
    private final String minionName;
    private final Vector spawnOffset;
    private final double followRange;
    private final float followSpeed;
    private final float maxDistance;
    private final String spawnSpellName;
    private final String deathSpellName;
    private final String attackSpellName;
    private Subspell spawnSpell;
    private Subspell deathSpell;
    private Subspell attackSpell;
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
    private List<PotionEffect> potionEffects;
    private Set<AttributeManager.AttributeInfo> attributes;

    public MinionSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        MagicItem magicBootsItem;
        MagicItem magicLeggingsItem;
        MagicItem magicChestplateItem;
        MagicItem magicHelmetItem;
        MagicItem magicOffHandItem;
        MagicItem magicMainHandItem;
        List<String> attributeList;
        this.minions = new HashMap<UUID, LivingEntity>();
        this.players = new HashMap<LivingEntity, UUID>();
        this.targets = new ConcurrentHashMap<UUID, LivingEntity>();
        List<String> c = this.getConfigStringList("mob-chances", null);
        if (c == null) {
            c = new ArrayList<String>();
        }
        if (c.isEmpty()) {
            c.add("Zombie 100");
        }
        this.creatureTypes = new EntityType[c.size()];
        this.chances = new int[c.size()];
        for (int i = 0; i < c.size(); ++i) {
            String[] data = c.get(i).split(" ");
            EntityType creatureType = Util.getEntityType(data[0]);
            int chance = 0;
            if (creatureType != null) {
                try {
                    chance = Integer.parseInt(data[1]);
                }
                catch (NumberFormatException numberFormatException) {
                    // empty catch block
                }
            }
            this.creatureTypes[i] = creatureType;
            this.chances[i] = chance;
        }
        List<String> potionEffectList = this.getConfigStringList("potion-effects", null);
        if (potionEffectList != null && !potionEffectList.isEmpty()) {
            this.potionEffects = new ArrayList<PotionEffect>();
            for (String potion : potionEffectList) {
                String[] split = potion.split(" ");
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
                    MagicSpells.error("MinionSpell '" + this.internalName + "' has an invalid potion effect string " + potion);
                }
            }
        }
        if ((attributeList = this.getConfigStringList("attributes", null)) != null && !attributeList.isEmpty()) {
            this.attributes = MagicSpells.getAttributeManager().getAttributes(attributeList);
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
        this.minionTargetList = new ValidTargetList((Spell)this, this.getConfigStringList("minion-targets", null), null);
        this.mainHandItemDropChance = this.getConfigFloat("main-hand-drop-chance", 0.0f) / 100.0f;
        this.offHandItemDropChance = this.getConfigFloat("off-hand-drop-chance", 0.0f) / 100.0f;
        this.helmetDropChance = this.getConfigFloat("helmet-drop-chance", 0.0f) / 100.0f;
        this.chestplateDropChance = this.getConfigFloat("chestplate-drop-chance", 0.0f) / 100.0f;
        this.leggingsDropChance = this.getConfigFloat("leggings-drop-chance", 0.0f) / 100.0f;
        this.bootsDropChance = this.getConfigFloat("boots-drop-chance", 0.0f) / 100.0f;
        this.spawnSpellName = this.getConfigString("spell-on-spawn", "");
        this.attackSpellName = this.getConfigString("spell-on-attack", "");
        this.deathSpellName = this.getConfigString("spell-on-death", "");
        this.spawnOffset = this.getConfigVector("spawn-offset", "1,0,0");
        this.followRange = this.getConfigDouble("follow-range", 1.5) * -1.0;
        this.followSpeed = this.getConfigFloat("follow-speed", 1.0f);
        this.maxDistance = this.getConfigFloat("max-distance", 30.0f);
        this.powerAffectsHealth = this.getConfigBoolean("power-affects-health", false);
        this.powerHealthFactor = this.getConfigDouble("power-health-factor", 1.0);
        this.maxHealth = this.getConfigDouble("max-health", 20.0);
        this.health = this.getConfigDouble("health", 20.0);
        this.minionName = this.getConfigString("minion-name", "");
        this.gravity = this.getConfigBoolean("gravity", true);
        this.baby = this.getConfigBoolean("baby", false);
        this.preventCombust = this.getConfigBoolean("prevent-sun-burn", true);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spawnSpell = new Subspell(this.spawnSpellName);
        if (!this.spawnSpell.process() && !this.spawnSpellName.isEmpty()) {
            MagicSpells.error("MinionSpell '" + this.internalName + "' has an invalid spell-on-spawn defined!");
            this.spawnSpell = null;
        }
        this.attackSpell = new Subspell(this.attackSpellName);
        if (!this.attackSpell.process() && !this.attackSpellName.isEmpty()) {
            MagicSpells.error("MinionSpell '" + this.internalName + "' has an invalid spell-on-attack defined!");
            this.attackSpell = null;
        }
        this.deathSpell = new Subspell(this.deathSpellName);
        if (!this.deathSpell.process() && !this.deathSpellName.isEmpty()) {
            MagicSpells.error("MinionSpell '" + this.internalName + "' has an invalid spell-on-death defined!");
            this.deathSpell = null;
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        if (!(entity instanceof Player)) {
            return true;
        }
        Player player = (Player)entity;
        EntityType creatureType = null;
        int num = this.random.nextInt(100);
        int n = 0;
        for (int i = 0; i < this.creatureTypes.length; ++i) {
            if (num < this.chances[i] + n) {
                creatureType = this.creatureTypes[i];
                break;
            }
            n += this.chances[i];
        }
        if (creatureType == null) {
            return false;
        }
        Location loc = player.getLocation().clone();
        Vector startDir = loc.clone().getDirection().setY(0).normalize();
        Vector horizOffset = new Vector(-startDir.getZ(), 0.0, startDir.getX()).normalize();
        loc.add(horizOffset.multiply(this.spawnOffset.getZ())).getBlock().getLocation();
        loc.add(startDir.clone().multiply(this.spawnOffset.getX()));
        loc.setY(loc.getY() + this.spawnOffset.getY());
        LivingEntity minion = (LivingEntity)player.getWorld().spawnEntity(loc, creatureType);
        if (!(minion instanceof Creature)) {
            minion.remove();
            MagicSpells.error("MinionSpell '" + this.internalName + "' Can only summon creatures!");
            return false;
        }
        if (minion instanceof Zombie) {
            ((Zombie)minion).setBaby(this.baby);
        }
        minion.setGravity(this.gravity);
        minion.setCustomName(Util.colorize(this.minionName.replace("%c", player.getName())));
        minion.setCustomNameVisible(true);
        if (this.powerAffectsHealth) {
            Util.setMaxHealth(minion, this.maxHealth * (double)power * this.powerHealthFactor);
            minion.setHealth(this.health * (double)power * this.powerHealthFactor);
        } else {
            Util.setMaxHealth(minion, this.maxHealth);
            minion.setHealth(this.health);
        }
        if (this.spawnSpell != null) {
            if (this.spawnSpell.isTargetedLocationSpell()) {
                this.spawnSpell.castAtLocation((LivingEntity)player, minion.getLocation(), power);
            } else if (this.spawnSpell.isTargetedEntityFromLocationSpell()) {
                this.spawnSpell.castAtEntityFromLocation((LivingEntity)player, minion.getLocation(), minion, power);
            } else if (this.spawnSpell.isTargetedEntitySpell()) {
                this.spawnSpell.castAtEntity((LivingEntity)player, minion, power);
            }
        }
        if (this.potionEffects != null) {
            minion.addPotionEffects(this.potionEffects);
        }
        if (this.attributes != null) {
            MagicSpells.getAttributeManager().addEntityAttributes(minion, this.attributes);
        }
        EntityEquipment eq = minion.getEquipment();
        if (this.mainHandItem != null) {
            eq.setItemInMainHand(this.mainHandItem.clone());
        }
        if (this.offHandItem != null) {
            eq.setItemInOffHand(this.offHandItem.clone());
        }
        if (this.helmet != null) {
            eq.setHelmet(this.helmet.clone());
        }
        if (this.chestplate != null) {
            eq.setChestplate(this.chestplate.clone());
        }
        if (this.leggings != null) {
            eq.setLeggings(this.leggings.clone());
        }
        if (this.boots != null) {
            eq.setBoots(this.boots.clone());
        }
        eq.setItemInMainHandDropChance(this.mainHandItemDropChance);
        eq.setItemInOffHandDropChance(this.offHandItemDropChance);
        eq.setHelmetDropChance(this.helmetDropChance);
        eq.setChestplateDropChance(this.chestplateDropChance);
        eq.setLeggingsDropChance(this.leggingsDropChance);
        eq.setBootsDropChance(this.bootsDropChance);
        this.minions.put(player.getUniqueId(), minion);
        this.players.put(minion, player.getUniqueId());
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.minions.containsKey(entity.getUniqueId());
    }

    public boolean isMinion(Entity entity) {
        return this.minions.containsValue(entity);
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        LivingEntity minion = this.minions.remove(entity.getUniqueId());
        if (minion != null && !minion.isDead()) {
            minion.remove();
        }
        this.players.remove(minion);
        this.targets.remove(entity.getUniqueId());
    }

    @Override
    protected void turnOff() {
        Util.forEachValueOrdered(this.minions, Entity::remove);
        this.minions.clear();
        this.players.clear();
        this.targets.clear();
    }

    @EventHandler
    public void onEntityTarget(EntityTargetEvent e) {
        if (this.minions.isEmpty() || e.getTarget() == null) {
            return;
        }
        if (!(e.getEntity() instanceof LivingEntity)) {
            return;
        }
        if (!this.isMinion(e.getEntity())) {
            return;
        }
        LivingEntity minion = (LivingEntity)e.getEntity();
        Player pl = Bukkit.getPlayer((UUID)this.players.get(minion));
        if (this.targets.get(pl.getUniqueId()) == null || !this.targets.containsKey(pl.getUniqueId()) || !this.targets.get(pl.getUniqueId()).isValid()) {
            e.setCancelled(true);
            return;
        }
        if (this.isExpired((LivingEntity)pl)) {
            this.turnOff((LivingEntity)pl);
            return;
        }
        LivingEntity target = this.targets.get(pl.getUniqueId());
        if (e.getTarget().equals(target)) {
            return;
        }
        if (target.isDead() || target.equals(pl) || target.equals(minion)) {
            e.setCancelled(true);
            return;
        }
        e.setTarget((Entity)target);
        this.addUseAndChargeCost((LivingEntity)pl);
        MagicSpells.getVolatileCodeHandler().setTarget(minion, target);
    }

    @EventHandler(ignoreCancelled=true)
    public void onEntityDamage(EntityDamageByEntityEvent e) {
        Object owner;
        LivingEntity minion;
        Entity entity = e.getEntity();
        Entity damager = e.getDamager();
        if (damager == null || entity == null) {
            return;
        }
        if (damager.isDead() || !damager.isValid()) {
            return;
        }
        if (entity.isDead() || !entity.isValid()) {
            return;
        }
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        if (entity instanceof Player && this.isActive((LivingEntity)((Player)entity))) {
            LivingEntity previousTarget;
            LivingEntity shooter;
            Player pl = (Player)entity;
            if (this.minions.get(pl.getUniqueId()).equals(damager)) {
                this.targets.remove(pl.getUniqueId());
                MagicSpells.getVolatileCodeHandler().setTarget(this.minions.get(pl.getUniqueId()), null);
                e.setCancelled(true);
                return;
            }
            if (damager instanceof Projectile && ((Projectile)damager).getShooter() instanceof LivingEntity && (shooter = (LivingEntity)((Projectile)damager).getShooter()).isValid() && !shooter.isDead()) {
                damager = shooter;
            }
            if ((previousTarget = this.targets.get(pl.getUniqueId())) != null && previousTarget.getWorld().equals(pl.getWorld()) && pl.getLocation().distanceSquared(previousTarget.getLocation()) < pl.getLocation().distanceSquared(damager.getLocation())) {
                return;
            }
            this.targets.put(pl.getUniqueId(), (LivingEntity)damager);
            MagicSpells.getVolatileCodeHandler().setTarget(this.minions.get(pl.getUniqueId()), (LivingEntity)damager);
            return;
        }
        if (this.isMinion(entity)) {
            minion = (LivingEntity)entity;
            owner = Bukkit.getPlayer((UUID)this.players.get(minion));
            if (owner == null || !owner.isOnline() || !owner.isValid()) {
                return;
            }
            if (damager.equals(owner)) {
                e.setCancelled(true);
                return;
            }
            if (((LivingEntity)entity).getHealth() - e.getFinalDamage() <= 0.0 && this.deathSpell != null) {
                if (this.deathSpell.isTargetedLocationSpell()) {
                    this.deathSpell.castAtLocation((LivingEntity)owner, minion.getLocation(), 1.0f);
                } else if (this.deathSpell.isTargetedEntityFromLocationSpell()) {
                    this.deathSpell.castAtEntityFromLocation((LivingEntity)owner, minion.getLocation(), minion, 1.0f);
                } else if (this.deathSpell.isTargetedEntitySpell()) {
                    this.deathSpell.castAtEntity((LivingEntity)owner, minion, 1.0f);
                }
            }
            if (owner.getWorld().equals(minion.getWorld()) && owner.getLocation().distanceSquared(minion.getLocation()) > (double)(this.maxDistance * this.maxDistance)) {
                return;
            }
            if (this.targets.get(owner.getUniqueId()) == null || this.targets.get(owner.getUniqueId()).isDead() || !this.targets.get(owner.getUniqueId()).isValid()) {
                LivingEntity minionDamager = null;
                if (damager instanceof Projectile && ((Projectile)damager).getShooter() instanceof LivingEntity) {
                    LivingEntity shooter = (LivingEntity)((Projectile)damager).getShooter();
                    if (shooter.isValid() && !shooter.isDead()) {
                        minionDamager = shooter;
                    }
                } else if (damager instanceof LivingEntity) {
                    minionDamager = (LivingEntity)damager;
                }
                if (minionDamager != null) {
                    this.targets.put(owner.getUniqueId(), minionDamager);
                    MagicSpells.getVolatileCodeHandler().setTarget(minion, minionDamager);
                }
            }
        }
        if (damager instanceof Player) {
            Player pl = (Player)damager;
            if (!this.isActive((LivingEntity)pl)) {
                return;
            }
            for (BuffSpell buff : MagicSpells.getBuffManager().getActiveBuffs((LivingEntity)pl)) {
                if (!(buff instanceof MinionSpell) || !entity.equals(((MinionSpell)buff).minions.get(pl.getUniqueId()))) continue;
                e.setCancelled(true);
                return;
            }
            if (this.isMinion(entity) && this.minions.get(pl.getUniqueId()).equals(entity)) {
                e.setCancelled(true);
                return;
            }
            if (!this.minionTargetList.canTarget(entity)) {
                return;
            }
            this.addUseAndChargeCost((LivingEntity)pl);
            this.targets.put(pl.getUniqueId(), (LivingEntity)entity);
            MagicSpells.getVolatileCodeHandler().setTarget(this.minions.get(pl.getUniqueId()), (LivingEntity)entity);
        }
        if (this.isMinion(damager)) {
            minion = (LivingEntity)damager;
            owner = Bukkit.getPlayer((UUID)this.players.get(minion));
            if (owner == null || !owner.isOnline() || !owner.isValid()) {
                return;
            }
            if (this.attackSpell != null) {
                if (this.attackSpell.isTargetedLocationSpell()) {
                    this.attackSpell.castAtLocation((LivingEntity)owner, minion.getLocation(), 1.0f);
                } else if (this.attackSpell.isTargetedEntityFromLocationSpell()) {
                    this.attackSpell.castAtEntityFromLocation((LivingEntity)owner, minion.getLocation(), (LivingEntity)entity, 1.0f);
                } else if (this.attackSpell.isTargetedEntitySpell()) {
                    this.attackSpell.castAtEntity((LivingEntity)owner, (LivingEntity)entity, 1.0f);
                }
            }
        }
        if (this.targets.containsValue(entity) && ((LivingEntity)entity).getHealth() - e.getFinalDamage() <= 0.0) {
            for (UUID id : this.targets.keySet()) {
                Player pl;
                if (!this.targets.get(id).equals(entity) || (pl = Bukkit.getPlayer((UUID)id)) == null || !pl.isValid() || !pl.isOnline()) continue;
                this.targets.remove(id);
                MagicSpells.getVolatileCodeHandler().setTarget(this.minions.get(id), null);
                Location loc = pl.getLocation().clone();
                loc.add(loc.getDirection().setY(0).normalize().multiply(this.followRange));
                MagicSpells.getVolatileCodeHandler().creaturePathToLoc((Creature)this.minions.get(pl.getUniqueId()), loc, this.followSpeed);
            }
        }
    }

    @EventHandler(ignoreCancelled=true)
    public void onSpellTarget(SpellTargetEvent e) {
        if (!(e.getSpell() instanceof SpellDamageSpell)) {
            return;
        }
        if (!this.isActive(e.getCaster())) {
            return;
        }
        if (e.getTarget().equals(this.minions.get(e.getCaster().getUniqueId()))) {
            e.setCancelled(true);
        }
    }

    @EventHandler
    public void onEntityDeath(EntityDeathEvent e) {
        if (!this.isMinion((Entity)e.getEntity())) {
            return;
        }
        EntityEquipment eq = e.getEntity().getEquipment();
        ArrayList<ItemStack> newDrops = new ArrayList<ItemStack>();
        for (ItemStack drop : e.getDrops()) {
            for (int i = 0; i < eq.getArmorContents().length; ++i) {
                if (!drop.equals((Object)eq.getArmorContents()[i])) continue;
                newDrops.add(drop);
            }
            if (!drop.equals((Object)this.mainHandItem) && !drop.equals((Object)this.offHandItem)) continue;
            newDrops.add(drop);
        }
        e.getDrops().clear();
        e.setDroppedExp(0);
        for (ItemStack item : newDrops) {
            e.getDrops().add(item);
        }
        Player pl = Bukkit.getPlayer((UUID)this.players.get(e.getEntity()));
        if (pl == null || !pl.isValid() || !pl.isOnline()) {
            return;
        }
        this.turnOffBuff((LivingEntity)pl);
    }

    @EventHandler(ignoreCancelled=true)
    public void onPlayerMove(PlayerMoveEvent e) {
        if (e.getFrom().getBlock().equals(e.getTo().getBlock())) {
            return;
        }
        Player pl = e.getPlayer();
        if (!this.isActive((LivingEntity)pl)) {
            return;
        }
        LivingEntity minion = this.minions.get(pl.getUniqueId());
        if (pl.getWorld().equals(minion.getWorld()) && pl.getLocation().distanceSquared(minion.getLocation()) > (double)(this.maxDistance * this.maxDistance) || this.targets.get(pl.getUniqueId()) == null || !this.targets.containsKey(pl.getUniqueId())) {
            if (this.targets.get(pl.getUniqueId()) != null) {
                this.targets.remove(pl.getUniqueId());
                MagicSpells.getVolatileCodeHandler().setTarget(minion, null);
            }
            Location loc = pl.getLocation().clone();
            loc.add(loc.getDirection().setY(0).normalize().multiply(this.followRange));
            MagicSpells.getVolatileCodeHandler().creaturePathToLoc((Creature)this.minions.get(pl.getUniqueId()), loc, this.followSpeed);
        }
    }

    @EventHandler(ignoreCancelled=true)
    public void onEntityCombust(EntityCombustEvent e) {
        if (!this.preventCombust || !this.isMinion(e.getEntity())) {
            return;
        }
        e.setCancelled(true);
    }
}

