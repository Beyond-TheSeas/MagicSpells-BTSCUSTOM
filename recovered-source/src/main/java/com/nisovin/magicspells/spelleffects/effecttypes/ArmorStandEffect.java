/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerArmorStandManipulateEvent
 *  org.bukkit.inventory.ItemStack
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.EntityData;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerArmorStandManipulateEvent;
import org.bukkit.inventory.ItemStack;

public class ArmorStandEffect
extends SpellEffect
implements Listener {
    public static final String ENTITY_TAG = "MS_ARMOR_STAND";
    private ConfigurationSection section;
    private boolean gravity;
    private String customName;
    private List<String> scoreboardTags;
    private boolean customNameVisible;
    private ItemStack headItem;
    private ItemStack mainhandItem;
    private ItemStack offhandItem;
    private ItemStack chestplate;
    private ItemStack leggings;
    private ItemStack boots;

    @Override
    protected void loadFromConfig(ConfigurationSection config) {
        String strMagicItem;
        MagicItem magicItem;
        ConfigurationSection section = config.getConfigurationSection("armorstand");
        if (section == null) {
            return;
        }
        this.section = section;
        this.gravity = section.getBoolean("gravity", false);
        this.customName = section.getString("custom-name", "");
        this.customNameVisible = section.getBoolean("custom-name-visible", false);
        this.scoreboardTags = new ArrayList<String>();
        String scoreboardTagsString = section.getString("scoreboard-tags", "");
        if (!scoreboardTagsString.isEmpty()) {
            for (String s : scoreboardTagsString.split(",")) {
                if (s.isEmpty()) continue;
                this.scoreboardTags.add(s);
            }
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = section.getString("head", ""))) != null) {
            this.headItem = magicItem.getItemStack();
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = section.getString("mainhand", ""))) != null) {
            this.mainhandItem = magicItem.getItemStack();
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = section.getString("offhand", ""))) != null) {
            this.offhandItem = magicItem.getItemStack();
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = section.getString("chestplate", ""))) != null) {
            this.chestplate = magicItem.getItemStack();
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = section.getString("leggings", ""))) != null) {
            this.leggings = magicItem.getItemStack();
        }
        if ((magicItem = MagicItems.getMagicItemFromString(strMagicItem = section.getString("boots", ""))) != null) {
            this.boots = magicItem.getItemStack();
        }
        MagicSpells.registerEvents(this);
    }

    @Override
    protected ArmorStand playArmorStandEffectLocation(Location location, Player caster) {
        EntityData entityData = new EntityData(this.section, caster);
        entityData.setEntityType(EntityType.ARMOR_STAND);
        ArmorStand armorStand = (ArmorStand)entityData.spawn(location);
        armorStand.addScoreboardTag(ENTITY_TAG);
        for (String scoreboardTag : this.scoreboardTags) {
            armorStand.addScoreboardTag(scoreboardTag);
        }
        armorStand.setGravity(this.gravity);
        armorStand.setSilent(true);
        armorStand.setCustomName(this.customName);
        armorStand.setCustomNameVisible(this.customNameVisible);
        if (this.headItem != null) {
            armorStand.setHelmet(this.headItem);
        }
        if (this.mainhandItem != null) {
            armorStand.setItemInHand(this.mainhandItem);
        }
        if (this.chestplate != null) {
            armorStand.setChestplate(this.chestplate);
        }
        if (this.leggings != null) {
            armorStand.setLeggings(this.leggings);
        }
        if (this.mainhandItem != null) {
            armorStand.setBoots(this.boots);
        }
        return armorStand;
    }

    @EventHandler
    public void onArmorstandInteract(PlayerArmorStandManipulateEvent e) {
        if (e.getRightClicked().getScoreboardTags().contains(ENTITY_TAG)) {
            e.setCancelled(true);
        }
    }

    public ItemStack getOffhandItem() {
        return this.offhandItem;
    }
}

