/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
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

public interface VolatileCodeHandle {
    public void addPotionGraphicalEffect(LivingEntity var1, int var2, int var3);

    public void creaturePathToLoc(Creature var1, Location var2, float var3);

    public void sendFakeSlotUpdate(Player var1, int var2, ItemStack var3);

    public boolean simulateTnt(Location var1, LivingEntity var2, float var3, boolean var4);

    public boolean createExplosionByEntity(Entity var1, Location var2, float var3, boolean var4, boolean var5);

    public void setExperienceBar(Player var1, int var2, float var3);

    public void setTarget(LivingEntity var1, LivingEntity var2);

    public void setFallingBlockHurtEntities(FallingBlock var1, float var2, int var3);

    public void setKiller(LivingEntity var1, Player var2);

    public void playDragonDeathEffect(Location var1);

    public void addAILookAtPlayer(LivingEntity var1, int var2);

    public void setClientVelocity(Player var1, Vector var2);

    public double getAbsorptionHearts(LivingEntity var1);

    public void setAbsorptionHearts(LivingEntity var1, double var2);

    public String getSkinData(Player var1);

    public void setTexture(SkullMeta var1, String var2, String var3, String var4, OfflinePlayer var5);

    public void setTexture(SkullMeta var1, String var2, String var3);

    public void setSkin(Player var1, String var2, String var3);

    public ItemStack setNBTString(ItemStack var1, String var2, String var3);

    public String getNBTString(ItemStack var1, String var2);

    public void setInventoryTitle(Player var1, String var2, int var3);

    public Recipe createCookingRecipe(String var1, NamespacedKey var2, String var3, ItemStack var4, Material var5, float var6, int var7);

    public Recipe createStonecutterRecipe(NamespacedKey var1, String var2, ItemStack var3, Material var4);

    public Recipe createSmithingRecipe(NamespacedKey var1, ItemStack var2, Material var3, Material var4);

    public String colorize(String var1);

    public void sendActionBarMessage(Player var1, String var2);

    public int getCustomModelData(ItemMeta var1);
}

