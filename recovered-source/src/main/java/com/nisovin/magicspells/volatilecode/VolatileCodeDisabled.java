/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  net.md_5.bungee.api.ChatMessageType
 *  net.md_5.bungee.api.chat.BaseComponent
 *  net.md_5.bungee.api.chat.TextComponent
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.entity.Creature
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.FallingBlock
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.Recipe
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.inventory.meta.SkullMeta
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.volatilecode;

import com.nisovin.magicspells.volatilecode.VolatileCodeHandle;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;

public class VolatileCodeDisabled
implements VolatileCodeHandle {
    @Override
    public void addPotionGraphicalEffect(LivingEntity entity, int color, int duration) {
    }

    @Override
    public void creaturePathToLoc(Creature creature, Location loc, float speed) {
    }

    @Override
    public void sendFakeSlotUpdate(Player player, int slot, ItemStack item) {
    }

    @Override
    public boolean simulateTnt(Location target, LivingEntity source, float explosionSize, boolean fire) {
        return false;
    }

    @Override
    public boolean createExplosionByEntity(Entity entity, Location location, float size, boolean fire, boolean breakBlocks) {
        return location.getWorld().createExplosion(location, size, fire);
    }

    @Override
    public void setExperienceBar(Player player, int level, float percent) {
    }

    @Override
    public void setTarget(LivingEntity entity, LivingEntity target) {
        if (entity instanceof Creature) {
            ((Creature)entity).setTarget(target);
        }
    }

    @Override
    public void setFallingBlockHurtEntities(FallingBlock block, float damage, int max) {
        block.setHurtEntities(true);
    }

    @Override
    public void playDragonDeathEffect(Location location) {
    }

    @Override
    public void setKiller(LivingEntity entity, Player killer) {
    }

    @Override
    public void addAILookAtPlayer(LivingEntity entity, int range) {
    }

    @Override
    public void setClientVelocity(Player player, Vector velocity) {
    }

    @Override
    public double getAbsorptionHearts(LivingEntity entity) {
        return 0.0;
    }

    @Override
    public void setAbsorptionHearts(LivingEntity entity, double amount) {
    }

    @Override
    public String getSkinData(Player player) {
        return null;
    }

    @Override
    public void setTexture(SkullMeta meta, String texture, String signature) {
    }

    @Override
    public void setSkin(Player player, String skin, String signature) {
    }

    @Override
    public void setTexture(SkullMeta meta, String texture, String signature, String uuid, OfflinePlayer offlinePlayer) {
    }

    @Override
    public ItemStack setNBTString(ItemStack item, String key, String value) {
        return null;
    }

    @Override
    public String getNBTString(ItemStack item, String key) {
        return null;
    }

    @Override
    public void setInventoryTitle(Player player, String title, int size) {
    }

    @Override
    public Recipe createCookingRecipe(String type, NamespacedKey namespaceKey, String group, ItemStack result, Material ingredient, float experience, int cookingTime) {
        return null;
    }

    @Override
    public Recipe createStonecutterRecipe(NamespacedKey namespaceKey, String group, ItemStack result, Material ingredient) {
        return null;
    }

    @Override
    public Recipe createSmithingRecipe(NamespacedKey namespaceKey, ItemStack result, Material base, Material addition) {
        return null;
    }

    @Override
    public String colorize(String message) {
        return message;
    }

    @Override
    public void sendActionBarMessage(Player player, String message) {
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent(message));
    }

    @Override
    public int getCustomModelData(ItemMeta meta) {
        return 0;
    }
}

