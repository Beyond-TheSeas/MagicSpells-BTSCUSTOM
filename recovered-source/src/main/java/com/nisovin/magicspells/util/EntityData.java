/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.DyeColor
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.AbstractHorse
 *  org.bukkit.entity.Ageable
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.ChestedHorse
 *  org.bukkit.entity.Creeper
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Horse
 *  org.bukkit.entity.Horse$Color
 *  org.bukkit.entity.Horse$Style
 *  org.bukkit.entity.Llama
 *  org.bukkit.entity.Llama$Color
 *  org.bukkit.entity.Parrot$Variant
 *  org.bukkit.entity.Pig
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Rabbit
 *  org.bukkit.entity.Rabbit$Type
 *  org.bukkit.entity.Sheep
 *  org.bukkit.entity.Slime
 *  org.bukkit.entity.Villager
 *  org.bukkit.entity.Villager$Profession
 *  org.bukkit.entity.Wolf
 *  org.bukkit.entity.Zombie
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.util.EulerAngle
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.Util;
import org.bukkit.DyeColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.AbstractHorse;
import org.bukkit.entity.Ageable;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.ChestedHorse;
import org.bukkit.entity.Creeper;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Horse;
import org.bukkit.entity.Llama;
import org.bukkit.entity.Parrot;
import org.bukkit.entity.Pig;
import org.bukkit.entity.Player;
import org.bukkit.entity.Rabbit;
import org.bukkit.entity.Sheep;
import org.bukkit.entity.Slime;
import org.bukkit.entity.Villager;
import org.bukkit.entity.Wolf;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.EulerAngle;
import org.bukkit.util.Vector;

public class EntityData {
    private EntityType entityType;
    private Material material;
    private DyeColor dyeColor;
    private DyeColor patternDyeColor;
    private Horse.Color horseColor;
    private Horse.Style horseStyle;
    private Rabbit.Type rabbitType;
    private Llama.Color llamaColor;
    private Parrot.Variant parrotVariant;
    private Villager.Profession profession;
    private final EulerAngle headAngle;
    private final EulerAngle bodyAngle;
    private final EulerAngle leftArmAngle;
    private final EulerAngle rightArmAngle;
    private final EulerAngle leftLegAngle;
    private final EulerAngle rightLegAngle;
    private final boolean baby;
    private final boolean tamed;
    private final boolean angry;
    private final boolean small;
    private final boolean marker;
    private final boolean visible;
    private final boolean hasArms;
    private final boolean powered;
    private final boolean chested;
    private final boolean saddled;
    private final boolean sheared;
    private final boolean hasBasePlate;
    private final boolean rotateRightArm;
    private final int size;
    private boolean isMob = false;
    private boolean isMisc = false;
    private boolean isPlayer = false;

    public EntityData(ConfigurationSection section, Player caster) {
        if (section == null) {
            throw new NullPointerException("section");
        }
        this.size = section.getInt("size", 0);
        this.baby = section.getBoolean("baby", false);
        this.tamed = section.getBoolean("tamed", false);
        this.angry = section.getBoolean("angry", false);
        this.small = section.getBoolean("small", false);
        this.marker = section.getBoolean("marker", false);
        this.visible = section.getBoolean("visible", true);
        this.hasArms = section.getBoolean("has-arms", true);
        this.chested = section.getBoolean("chested", false);
        this.powered = section.getBoolean("powered", false);
        this.saddled = section.getBoolean("saddled", false);
        this.sheared = section.getBoolean("sheared", false);
        this.hasBasePlate = section.getBoolean("has-base-plate", true);
        this.rotateRightArm = section.getBoolean("rotate-right-arm", false);
        Vector head = Util.getVector(section.getString("head-angle", "0,0,0"), caster);
        Vector body = Util.getVector(section.getString("body-angle", "0,0,0"), caster);
        Vector leftArm = Util.getVector(section.getString("left-arm-angle", "0,0,0"), caster);
        Vector rightArm = Util.getVector(section.getString("right-arm-angle", "0,0,0"), caster);
        Vector leftLeg = Util.getVector(section.getString("left-leg-angle", "0,0,0"), caster);
        Vector rightLeg = Util.getVector(section.getString("right-leg-angle", "0,0,0"), caster);
        this.headAngle = new EulerAngle(head.getX(), head.getY(), head.getZ());
        this.bodyAngle = new EulerAngle(body.getX(), body.getY(), body.getZ());
        this.leftArmAngle = new EulerAngle(leftArm.getX(), leftArm.getY(), leftArm.getZ());
        this.rightArmAngle = new EulerAngle(rightArm.getX(), rightArm.getY(), rightArm.getZ());
        this.leftLegAngle = new EulerAngle(leftLeg.getX(), leftLeg.getY(), leftLeg.getZ());
        this.rightLegAngle = new EulerAngle(rightLeg.getX(), rightLeg.getY(), rightLeg.getZ());
        String mat = section.getString("material", "");
        String type = section.getString("type", "");
        String color = section.getString("color", "");
        String patternColor = section.getString("pattern-color", "");
        String style = section.getString("style", "");
        String entity = section.getString("entity", "");
        String mainGeneType = section.getString("main-gene", "");
        String hiddenGeneType = section.getString("hidden-gene", "");
        switch (entity.toLowerCase()) {
            case "player": {
                this.entityType = EntityType.PLAYER;
                this.isPlayer = true;
                break;
            }
            case "wither_skeleton": {
                this.entityType = EntityType.WITHER_SKELETON;
                this.isMob = true;
                break;
            }
            case "zombie_villager": {
                this.entityType = EntityType.ZOMBIE_VILLAGER;
                this.isMob = true;
                break;
            }
            case "creeper": {
                this.entityType = EntityType.CREEPER;
                this.isMob = true;
                break;
            }
            case "villager": {
                this.entityType = EntityType.VILLAGER;
                this.isMob = true;
                try {
                    this.profession = Villager.Profession.valueOf((String)type.toUpperCase());
                }
                catch (Exception e) {
                    MagicSpells.error("Invalid villager profession: " + type);
                    this.profession = null;
                }
                break;
            }
            case "sheep": {
                this.entityType = EntityType.SHEEP;
                this.isMob = true;
                try {
                    this.dyeColor = DyeColor.valueOf((String)color.toUpperCase());
                }
                catch (Exception exception) {
                    MagicSpells.error("Invalid sheep color: " + color);
                    this.dyeColor = null;
                }
                break;
            }
            case "rabbit": {
                this.entityType = EntityType.RABBIT;
                this.isMob = true;
                try {
                    this.rabbitType = Rabbit.Type.valueOf((String)type.toUpperCase());
                }
                catch (Exception e) {
                    MagicSpells.error("Invalid rabbit type: " + type);
                    this.rabbitType = null;
                }
                break;
            }
            case "wolf": {
                this.entityType = EntityType.WOLF;
                this.isMob = true;
                try {
                    this.dyeColor = DyeColor.valueOf((String)color.toUpperCase());
                }
                catch (Exception exception) {
                    MagicSpells.error("Invalid wolf collar color: " + color);
                    this.dyeColor = null;
                }
                break;
            }
            case "pig": {
                this.entityType = EntityType.PIG;
                this.isMob = true;
                break;
            }
            case "iron_golem": {
                this.entityType = EntityType.IRON_GOLEM;
                this.isMob = true;
                break;
            }
            case "mooshroom": {
                this.entityType = EntityType.MUSHROOM_COW;
                this.isMob = true;
                break;
            }
            case "magma_cube": {
                this.entityType = EntityType.MAGMA_CUBE;
                this.isMob = true;
                break;
            }
            case "ocelot": {
                this.entityType = EntityType.OCELOT;
                this.isMob = true;
                break;
            }
            case "snow_golem": {
                this.entityType = EntityType.SNOWMAN;
                this.isMob = true;
                break;
            }
            case "wither": {
                this.entityType = EntityType.WITHER;
                this.isMob = true;
                break;
            }
            case "ender_dragon": {
                this.entityType = EntityType.ENDER_DRAGON;
                this.isMob = true;
                break;
            }
            case "horse": {
                this.entityType = EntityType.HORSE;
                this.isMob = true;
                try {
                    this.horseColor = Horse.Color.valueOf((String)color.toUpperCase());
                }
                catch (Exception exception) {
                    MagicSpells.error("Invalid horse color: " + color);
                    this.horseColor = null;
                }
                try {
                    this.horseStyle = Horse.Style.valueOf((String)style.toUpperCase());
                }
                catch (Exception exception) {
                    MagicSpells.error("Invalid horse style: " + style);
                    this.horseStyle = null;
                }
                break;
            }
            case "skeleton_horse": {
                this.entityType = EntityType.SKELETON_HORSE;
                this.isMob = true;
                break;
            }
            case "zombie_horse": {
                this.entityType = EntityType.ZOMBIE_HORSE;
                this.isMob = true;
                break;
            }
            case "mule": {
                this.entityType = EntityType.MULE;
                this.isMob = true;
                break;
            }
            case "donkey": {
                this.entityType = EntityType.DONKEY;
                this.isMob = true;
                break;
            }
            case "elder_guardian": {
                this.entityType = EntityType.ELDER_GUARDIAN;
                this.isMob = true;
                break;
            }
            case "slime": {
                this.entityType = EntityType.SLIME;
                this.isMob = true;
                break;
            }
            case "llama": {
                this.entityType = EntityType.LLAMA;
                this.isMob = true;
                try {
                    this.llamaColor = Llama.Color.valueOf((String)color.toUpperCase());
                }
                catch (Exception exception) {
                    MagicSpells.error("Invalid llama color: " + color);
                    this.llamaColor = null;
                }
                break;
            }
            case "polar_bear": {
                this.entityType = EntityType.POLAR_BEAR;
                this.isMob = true;
                break;
            }
            case "armor_stand": {
                this.entityType = EntityType.ARMOR_STAND;
                this.isMisc = true;
                break;
            }
            case "bat": {
                this.entityType = EntityType.BAT;
                this.isMob = true;
                break;
            }
            case "blaze": {
                this.entityType = EntityType.BLAZE;
                this.isMob = true;
                break;
            }
            case "enderman": {
                this.entityType = EntityType.ENDERMAN;
                this.isMob = true;
                this.material = Util.getMaterial(mat);
                if (this.material != null) break;
                MagicSpells.error("Invalid enderman material: " + mat);
                this.material = null;
                break;
            }
            case "ghast": {
                this.entityType = EntityType.GHAST;
                this.isMob = true;
                break;
            }
            case "guardian": {
                this.entityType = EntityType.GUARDIAN;
                this.isMob = true;
                break;
            }
            case "illusioner": {
                this.entityType = EntityType.ILLUSIONER;
                this.isMob = true;
                break;
            }
            case "vindicator": {
                this.entityType = EntityType.VINDICATOR;
                this.isMob = true;
                break;
            }
            case "evoker": {
                this.entityType = EntityType.EVOKER;
                this.isMob = true;
                break;
            }
            case "skeleton": {
                this.entityType = EntityType.SKELETON;
                this.isMob = true;
                break;
            }
            case "spider": {
                this.entityType = EntityType.SPIDER;
                this.isMob = true;
                break;
            }
            case "cave_spider": {
                this.entityType = EntityType.CAVE_SPIDER;
                this.isMob = true;
                break;
            }
            case "giant": {
                this.entityType = EntityType.GIANT;
                this.isMob = true;
                break;
            }
            case "zombie": {
                this.entityType = EntityType.ZOMBIE;
                this.isMob = true;
                break;
            }
            case "zombie_pigman": 
            case "zombified_piglin": {
                this.entityType = Util.getPigmanEntityType();
                this.isMob = true;
                break;
            }
            case "silverfish": {
                this.entityType = EntityType.SILVERFISH;
                this.isMob = true;
                break;
            }
            case "witch": {
                this.entityType = EntityType.WITCH;
                this.isMob = true;
                break;
            }
            case "endermite": {
                this.entityType = EntityType.ENDERMITE;
                this.isMob = true;
                break;
            }
            case "shulker": {
                this.entityType = EntityType.SHULKER;
                this.isMob = true;
                break;
            }
            case "cow": {
                this.entityType = EntityType.COW;
                this.isMob = true;
                break;
            }
            case "chicken": {
                this.entityType = EntityType.CHICKEN;
                this.isMob = true;
                break;
            }
            case "squid": {
                this.entityType = EntityType.SQUID;
                this.isMob = true;
                break;
            }
            case "parrot": {
                this.entityType = EntityType.PARROT;
                this.isMob = true;
                try {
                    this.parrotVariant = Parrot.Variant.valueOf((String)type.toUpperCase());
                }
                catch (Exception exception) {
                    MagicSpells.error("Invalid parrot variant: " + type);
                    this.parrotVariant = null;
                }
                break;
            }
            case "falling_block": {
                this.entityType = EntityType.FALLING_BLOCK;
                this.isMisc = true;
                this.material = Util.getMaterial(mat);
                if (this.material != null && this.material.isBlock()) break;
                MagicSpells.error("Invalid falling block material: " + mat);
                this.material = null;
                break;
            }
            case "item": {
                this.entityType = EntityType.DROPPED_ITEM;
                this.isMisc = true;
                this.material = Util.getMaterial(mat);
                if (this.material != null) break;
                MagicSpells.error("Invalid item material: " + mat);
            }
        }
    }

    public EntityType getEntityType() {
        return this.entityType;
    }

    public void setEntityType(EntityType entityType) {
        this.entityType = entityType;
    }

    public Material getMaterial() {
        return this.material;
    }

    public boolean isPlayer() {
        return this.isPlayer;
    }

    public boolean isMob() {
        return this.isMob;
    }

    public boolean isMisc() {
        return this.isMisc;
    }

    public boolean isBaby() {
        return this.baby;
    }

    public boolean isTamed() {
        return this.tamed;
    }

    public boolean isAngry() {
        return this.angry;
    }

    public boolean isPowered() {
        return this.powered;
    }

    public boolean isChested() {
        return this.chested;
    }

    public boolean isSaddled() {
        return this.saddled;
    }

    public boolean isSheared() {
        return this.sheared;
    }

    public int getSize() {
        return this.size;
    }

    public Villager.Profession getProfession() {
        return this.profession;
    }

    public Horse.Color getHorseColor() {
        return this.horseColor;
    }

    public Horse.Style getHorseStyle() {
        return this.horseStyle;
    }

    public DyeColor getDyeColor() {
        return this.dyeColor;
    }

    public DyeColor getPatternDyeColor() {
        return this.patternDyeColor;
    }

    public Llama.Color getLlamaColor() {
        return this.llamaColor;
    }

    public Parrot.Variant getParrotVariant() {
        return this.parrotVariant;
    }

    public Rabbit.Type getRabbitType() {
        return this.rabbitType;
    }

    public Entity spawn(Location location) {
        if (location == null) {
            throw new NullPointerException("location");
        }
        Entity entity = location.getWorld().spawnEntity(location, this.entityType);
        if (entity instanceof Ageable) {
            if (this.isBaby()) {
                ((Ageable)entity).setBaby();
            } else {
                ((Ageable)entity).setAdult();
            }
        }
        if (entity instanceof AbstractHorse && this.isSaddled()) {
            ((AbstractHorse)entity).getInventory().setSaddle(new ItemStack(Material.SADDLE));
        }
        if (entity instanceof ChestedHorse) {
            ((ChestedHorse)entity).setCarryingChest(this.isChested());
        }
        if (entity instanceof Slime) {
            ((Slime)entity).setSize(this.getSize());
        }
        switch (this.entityType) {
            case ARMOR_STAND: {
                ((ArmorStand)entity).setSmall(this.small);
                ((ArmorStand)entity).setArms(this.hasArms);
                ((ArmorStand)entity).setMarker(this.marker);
                ((ArmorStand)entity).setVisible(this.visible);
                ((ArmorStand)entity).setBasePlate(this.hasBasePlate);
                ((ArmorStand)entity).setHeadPose(this.headAngle);
                ((ArmorStand)entity).setBodyPose(this.bodyAngle);
                ((ArmorStand)entity).setLeftArmPose(this.leftArmAngle);
                ((ArmorStand)entity).setRightArmPose(this.rightArmAngle);
                ((ArmorStand)entity).setLeftLegPose(this.leftLegAngle);
                ((ArmorStand)entity).setRightLegPose(this.rightLegAngle);
                if (!this.rotateRightArm) break;
                float playerPitch = location.getPitch();
                double pitchRadians = Math.toRadians(playerPitch);
                ((ArmorStand)entity).setRightArmPose(new EulerAngle(pitchRadians, ((ArmorStand)entity).getRightArmPose().getY(), 0.0));
                break;
            }
            case ZOMBIE: {
                ((Zombie)entity).setBaby(this.isBaby());
                break;
            }
            case CREEPER: {
                ((Creeper)entity).setPowered(this.isPowered());
                break;
            }
            case ENDERMAN: {
                break;
            }
            case WOLF: {
                ((Wolf)entity).setAngry(this.isAngry());
                ((Wolf)entity).setTamed(this.isTamed());
                if (!this.isTamed()) break;
                ((Wolf)entity).setCollarColor(this.getDyeColor());
                break;
            }
            case VILLAGER: {
                ((Villager)entity).setProfession(this.getProfession());
                break;
            }
            case PIG: {
                ((Pig)entity).setSaddle(this.isSaddled());
                break;
            }
            case SHEEP: {
                ((Sheep)entity).setSheared(this.isSheared());
                ((Sheep)entity).setColor(this.getDyeColor());
                break;
            }
            case RABBIT: {
                ((Rabbit)entity).setRabbitType(this.getRabbitType());
                break;
            }
            case HORSE: {
                ((Horse)entity).setColor(this.getHorseColor());
                ((Horse)entity).setStyle(this.getHorseStyle());
                break;
            }
            case LLAMA: {
                ((Llama)entity).setColor(this.getLlamaColor());
                ((Llama)entity).getInventory().setDecor(new ItemStack(this.getMaterial()));
            }
        }
        return entity;
    }
}

