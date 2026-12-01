/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.mojang.authlib.GameProfile
 *  com.mojang.authlib.properties.Property
 *  net.md_5.bungee.api.ChatMessageType
 *  net.md_5.bungee.api.chat.BaseComponent
 *  net.md_5.bungee.api.chat.TextComponent
 *  net.minecraft.server.v1_12_R1.ChatMessage
 *  net.minecraft.server.v1_12_R1.Entity
 *  net.minecraft.server.v1_12_R1.EntityCreature
 *  net.minecraft.server.v1_12_R1.EntityEnderDragon
 *  net.minecraft.server.v1_12_R1.EntityFallingBlock
 *  net.minecraft.server.v1_12_R1.EntityHuman
 *  net.minecraft.server.v1_12_R1.EntityInsentient
 *  net.minecraft.server.v1_12_R1.EntityLiving
 *  net.minecraft.server.v1_12_R1.EntityPlayer
 *  net.minecraft.server.v1_12_R1.EntityTNTPrimed
 *  net.minecraft.server.v1_12_R1.IChatBaseComponent
 *  net.minecraft.server.v1_12_R1.ItemStack
 *  net.minecraft.server.v1_12_R1.NBTTagCompound
 *  net.minecraft.server.v1_12_R1.Packet
 *  net.minecraft.server.v1_12_R1.PacketPlayOutEntityDestroy
 *  net.minecraft.server.v1_12_R1.PacketPlayOutEntityStatus
 *  net.minecraft.server.v1_12_R1.PacketPlayOutEntityVelocity
 *  net.minecraft.server.v1_12_R1.PacketPlayOutExperience
 *  net.minecraft.server.v1_12_R1.PacketPlayOutOpenWindow
 *  net.minecraft.server.v1_12_R1.PacketPlayOutSetSlot
 *  net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntityLiving
 *  net.minecraft.server.v1_12_R1.PathEntity
 *  net.minecraft.server.v1_12_R1.PathfinderGoal
 *  net.minecraft.server.v1_12_R1.PathfinderGoalLookAtPlayer
 *  net.minecraft.server.v1_12_R1.PathfinderGoalSelector
 *  net.minecraft.server.v1_12_R1.World
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.NamespacedKey
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.Server
 *  org.bukkit.World
 *  org.bukkit.craftbukkit.v1_12_R1.CraftServer
 *  org.bukkit.craftbukkit.v1_12_R1.CraftWorld
 *  org.bukkit.craftbukkit.v1_12_R1.entity.CraftCreature
 *  org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity
 *  org.bukkit.craftbukkit.v1_12_R1.entity.CraftFallingBlock
 *  org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity
 *  org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer
 *  org.bukkit.craftbukkit.v1_12_R1.entity.CraftTNTPrimed
 *  org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack
 *  org.bukkit.entity.Creature
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.FallingBlock
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.entity.EntityTargetEvent$TargetReason
 *  org.bukkit.event.entity.ExplosionPrimeEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.Recipe
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.inventory.meta.SkullMeta
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.volatilecode.v1_12_R1;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.NotImplementedError;
import com.nisovin.magicspells.shaded.kotlin.collections.CollectionsKt;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.SafetyCheckUtils;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.volatilecode.VolatileCodeDisabled;
import com.nisovin.magicspells.volatilecode.VolatileCodeHandle;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.UUID;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import net.minecraft.server.v1_12_R1.ChatMessage;
import net.minecraft.server.v1_12_R1.EntityCreature;
import net.minecraft.server.v1_12_R1.EntityEnderDragon;
import net.minecraft.server.v1_12_R1.EntityFallingBlock;
import net.minecraft.server.v1_12_R1.EntityHuman;
import net.minecraft.server.v1_12_R1.EntityInsentient;
import net.minecraft.server.v1_12_R1.EntityLiving;
import net.minecraft.server.v1_12_R1.EntityPlayer;
import net.minecraft.server.v1_12_R1.EntityTNTPrimed;
import net.minecraft.server.v1_12_R1.IChatBaseComponent;
import net.minecraft.server.v1_12_R1.NBTTagCompound;
import net.minecraft.server.v1_12_R1.Packet;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityDestroy;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityStatus;
import net.minecraft.server.v1_12_R1.PacketPlayOutEntityVelocity;
import net.minecraft.server.v1_12_R1.PacketPlayOutExperience;
import net.minecraft.server.v1_12_R1.PacketPlayOutOpenWindow;
import net.minecraft.server.v1_12_R1.PacketPlayOutSetSlot;
import net.minecraft.server.v1_12_R1.PacketPlayOutSpawnEntityLiving;
import net.minecraft.server.v1_12_R1.PathEntity;
import net.minecraft.server.v1_12_R1.PathfinderGoal;
import net.minecraft.server.v1_12_R1.PathfinderGoalLookAtPlayer;
import net.minecraft.server.v1_12_R1.PathfinderGoalSelector;
import net.minecraft.server.v1_12_R1.World;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.craftbukkit.v1_12_R1.CraftServer;
import org.bukkit.craftbukkit.v1_12_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftCreature;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftFallingBlock;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_12_R1.entity.CraftTNTPrimed;
import org.bukkit.craftbukkit.v1_12_R1.inventory.CraftItemStack;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.FallingBlock;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.entity.ExplosionPrimeEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.Recipe;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u00c2\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\u0005\u00a2\u0006\u0002\u0010\u0002J\u0018\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u0010H\u0016J \u0010\u0011\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u0012\u001a\u00020\u00102\u0006\u0010\u0013\u001a\u00020\u0010H\u0016J\u0012\u0010\u0014\u001a\u00020\u00152\b\u0010\u0016\u001a\u0004\u0018\u00010\u0015H\u0016JB\u0010\u0017\u001a\u0004\u0018\u00010\u00182\u0006\u0010\u0019\u001a\u00020\u00152\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u00152\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 2\u0006\u0010!\u001a\u00020\"2\u0006\u0010#\u001a\u00020\u0010H\u0016J0\u0010$\u001a\u00020%2\u0006\u0010\r\u001a\u00020&2\u0006\u0010'\u001a\u00020(2\u0006\u0010)\u001a\u00020\"2\u0006\u0010*\u001a\u00020%2\u0006\u0010+\u001a\u00020%H\u0016J*\u0010,\u001a\u0004\u0018\u00010\u00182\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010-\u001a\u00020 2\u0006\u0010.\u001a\u00020 H\u0016J*\u0010/\u001a\u0004\u0018\u00010\u00182\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\u00152\u0006\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u001f\u001a\u00020 H\u0016J \u00100\u001a\u00020\f2\u0006\u00101\u001a\u0002022\u0006\u00103\u001a\u00020(2\u0006\u00104\u001a\u00020\"H\u0016J\u0010\u00105\u001a\u0002062\u0006\u0010\r\u001a\u00020\u000eH\u0016J\u0012\u00107\u001a\u00020\u00102\b\u00108\u001a\u0004\u0018\u000109H\u0016J\u0018\u0010:\u001a\u00020\u00152\u0006\u0010;\u001a\u00020\u001e2\u0006\u0010<\u001a\u00020\u0015H\u0016J\u0010\u0010=\u001a\u00020>2\u0006\u0010;\u001a\u00020\u001eH\u0002J\u0010\u0010?\u001a\u00020\u00152\u0006\u0010@\u001a\u00020AH\u0016J\u0010\u0010B\u001a\u00020\f2\u0006\u0010'\u001a\u00020(H\u0016J\u001a\u0010C\u001a\u00020\f2\u0006\u0010@\u001a\u00020A2\b\u0010\u0016\u001a\u0004\u0018\u00010\u0015H\u0016J\"\u0010D\u001a\u00020\f2\u0006\u0010@\u001a\u00020A2\u0006\u0010E\u001a\u00020\u00102\b\u0010;\u001a\u0004\u0018\u00010\u001eH\u0016J\u0018\u0010F\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010G\u001a\u000206H\u0016J\u0018\u0010H\u001a\u00020\f2\u0006\u0010@\u001a\u00020A2\u0006\u0010I\u001a\u00020JH\u0016J \u0010K\u001a\u00020\f2\u0006\u0010@\u001a\u00020A2\u0006\u0010L\u001a\u00020\u00102\u0006\u0010M\u001a\u00020\"H\u0016J \u0010N\u001a\u00020\f2\u0006\u0010O\u001a\u00020P2\u0006\u0010Q\u001a\u00020\"2\u0006\u0010R\u001a\u00020\u0010H\u0016J \u0010S\u001a\u00020\f2\u0006\u0010@\u001a\u00020A2\u0006\u0010T\u001a\u00020\u00152\u0006\u0010)\u001a\u00020\u0010H\u0016J\u0018\u0010U\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010V\u001a\u00020AH\u0016J \u0010W\u001a\u00020\u001e2\u0006\u0010;\u001a\u00020\u001e2\u0006\u0010<\u001a\u00020\u00152\u0006\u0010X\u001a\u00020\u0015H\u0016J \u0010Y\u001a\u00020\f2\u0006\u0010@\u001a\u00020A2\u0006\u0010Z\u001a\u00020\u00152\u0006\u0010[\u001a\u00020\u0015H\u0016J\u001c\u0010\\\u001a\u00020\f2\b\u0010\r\u001a\u0004\u0018\u00010\u000e2\b\u0010]\u001a\u0004\u0018\u00010\u000eH\u0016J\"\u0010^\u001a\u00020_2\u0006\u0010`\u001a\u00020_2\u0006\u0010a\u001a\u00020\u00152\b\u0010[\u001a\u0004\u0018\u00010\u0015H\u0002J \u0010^\u001a\u00020\f2\u0006\u00108\u001a\u00020b2\u0006\u0010a\u001a\u00020\u00152\u0006\u0010[\u001a\u00020\u0015H\u0016J2\u0010^\u001a\u00020\f2\u0006\u00108\u001a\u00020b2\u0006\u0010a\u001a\u00020\u00152\u0006\u0010[\u001a\u00020\u00152\b\u0010c\u001a\u0004\u0018\u00010\u00152\u0006\u0010d\u001a\u00020eH\u0016J(\u0010f\u001a\u00020%2\u0006\u0010]\u001a\u00020(2\u0006\u0010g\u001a\u00020\u000e2\u0006\u0010h\u001a\u00020\"2\u0006\u0010*\u001a\u00020%H\u0016R\u0014\u0010\u0003\u001a\b\u0012\u0002\b\u0003\u0018\u00010\u0004X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0005\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\u0006X\u0082\u000e\u00a2\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u000e\u00a2\u0006\u0002\n\u0000\u00a8\u0006i"}, d2={"Lcom/nisovin/magicspells/volatilecode/v1_12_R1/VolatileCode1_12_R1;", "Lcom/nisovin/magicspells/volatilecode/VolatileCodeHandle;", "()V", "craftMetaSkullClass", "Ljava/lang/Class;", "craftMetaSkullProfileField", "Ljava/lang/reflect/Field;", "entityFallingBlockFallHurtAmountField", "entityFallingBlockFallHurtMaxField", "fallback", "Lcom/nisovin/magicspells/volatilecode/VolatileCodeDisabled;", "addAILookAtPlayer", "", "entity", "Lorg/bukkit/entity/LivingEntity;", "range", "", "addPotionGraphicalEffect", "color", "duration", "colorize", "", "message", "createCookingRecipe", "Lorg/bukkit/inventory/Recipe;", "type", "namespaceKey", "Lorg/bukkit/NamespacedKey;", "group", "result", "Lorg/bukkit/inventory/ItemStack;", "ingredient", "Lorg/bukkit/Material;", "experience", "", "cookingTime", "createExplosionByEntity", "", "Lorg/bukkit/entity/Entity;", "location", "Lorg/bukkit/Location;", "size", "fire", "breakBlocks", "createSmithingRecipe", "base", "addition", "createStonecutterRecipe", "creaturePathToLoc", "creature", "Lorg/bukkit/entity/Creature;", "loc", "speed", "getAbsorptionHearts", "", "getCustomModelData", "meta", "Lorg/bukkit/inventory/meta/ItemMeta;", "getNBTString", "item", "key", "getNBTTag", "Lnet/minecraft/server/v1_12_R1/NBTTagCompound;", "getSkinData", "player", "Lorg/bukkit/entity/Player;", "playDragonDeathEffect", "sendActionBarMessage", "sendFakeSlotUpdate", "slot", "setAbsorptionHearts", "amount", "setClientVelocity", "velocity", "Lorg/bukkit/util/Vector;", "setExperienceBar", "level", "percent", "setFallingBlockHurtEntities", "block", "Lorg/bukkit/entity/FallingBlock;", "damage", "max", "setInventoryTitle", "title", "setKiller", "killer", "setNBTString", "value", "setSkin", "skin", "signature", "setTarget", "target", "setTexture", "Lcom/mojang/authlib/GameProfile;", "profile", "texture", "Lorg/bukkit/inventory/meta/SkullMeta;", "uuid", "offlinePlayer", "Lorg/bukkit/OfflinePlayer;", "simulateTnt", "source", "explosionSize", "MagicSpells"})
public final class VolatileCode1_12_R1
implements VolatileCodeHandle {
    private VolatileCodeDisabled fallback = new VolatileCodeDisabled();
    private Field entityFallingBlockFallHurtAmountField;
    private Field entityFallingBlockFallHurtMaxField;
    private Class<?> craftMetaSkullClass;
    private Field craftMetaSkullProfileField;

    @Override
    public void addPotionGraphicalEffect(@NotNull LivingEntity entity, int color, int duration) {
        Intrinsics.checkNotNullParameter(entity, "entity");
    }

    @Override
    public void creaturePathToLoc(@NotNull Creature creature, @NotNull Location loc, float speed) {
        EntityCreature entity;
        Intrinsics.checkNotNullParameter(creature, "creature");
        Intrinsics.checkNotNullParameter(loc, "loc");
        EntityCreature entityCreature = entity = ((CraftCreature)creature).getHandle();
        Intrinsics.checkNotNullExpressionValue(entityCreature, "entity");
        PathEntity pathEntity = entityCreature.getNavigation().a(loc.getX(), loc.getY(), loc.getZ());
        entity.getNavigation().a(pathEntity, (double)speed);
    }

    @Override
    public void sendFakeSlotUpdate(@NotNull Player player, int slot, @Nullable ItemStack item) {
        Intrinsics.checkNotNullParameter(player, "player");
        net.minecraft.server.v1_12_R1.ItemStack nmsItem = null;
        nmsItem = item != null ? CraftItemStack.asNMSCopy((ItemStack)item) : (net.minecraft.server.v1_12_R1.ItemStack)null;
        int n = (short)slot + 36;
        net.minecraft.server.v1_12_R1.ItemStack itemStack = nmsItem;
        Intrinsics.checkNotNull(itemStack);
        PacketPlayOutSetSlot packet = new PacketPlayOutSetSlot(0, n, itemStack);
        ((CraftPlayer)player).getHandle().playerConnection.sendPacket((Packet)packet);
    }

    @Override
    public boolean simulateTnt(@NotNull Location target, @NotNull LivingEntity source, float explosionSize, boolean fire) {
        Intrinsics.checkNotNullParameter(target, "target");
        Intrinsics.checkNotNullParameter(source, "source");
        org.bukkit.World world = target.getWorld();
        if (world == null) {
            throw new NullPointerException("null cannot be cast to non-null type org.bukkit.craftbukkit.v1_12_R1.CraftWorld");
        }
        EntityTNTPrimed e = new EntityTNTPrimed((World)((CraftWorld)world).getHandle(), target.getX(), target.getY(), target.getZ(), ((CraftLivingEntity)source).getHandle());
        Server server = Bukkit.getServer();
        if (server == null) {
            throw new NullPointerException("null cannot be cast to non-null type org.bukkit.craftbukkit.v1_12_R1.CraftServer");
        }
        CraftTNTPrimed c = new CraftTNTPrimed((CraftServer)server, e);
        ExplosionPrimeEvent event = new ExplosionPrimeEvent((Entity)c, explosionSize, fire);
        EventUtil.call((Event)event);
        return event.isCancelled();
    }

    @Override
    public boolean createExplosionByEntity(@NotNull Entity entity, @NotNull Location location, float size, boolean fire, boolean breakBlocks) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        Intrinsics.checkNotNullParameter(location, "location");
        org.bukkit.World world = location.getWorld();
        if (world == null) {
            throw new NullPointerException("null cannot be cast to non-null type org.bukkit.craftbukkit.v1_12_R1.CraftWorld");
        }
        return !((CraftWorld)world).getHandle().createExplosion((net.minecraft.server.v1_12_R1.Entity)((CraftEntity)entity).getHandle(), (double)location.getX(), (double)location.getY(), (double)location.getZ(), (float)size, (boolean)fire, (boolean)breakBlocks).wasCanceled;
    }

    @Override
    public void setExperienceBar(@NotNull Player player, int level, float percent) {
        Intrinsics.checkNotNullParameter(player, "player");
        PacketPlayOutExperience packet = new PacketPlayOutExperience(percent, player.getTotalExperience(), level);
        ((CraftPlayer)player).getHandle().playerConnection.sendPacket((Packet)packet);
    }

    @Override
    public void setTarget(@Nullable LivingEntity entity, @Nullable LivingEntity target) {
        if (entity instanceof Creature) {
            ((Creature)entity).setTarget(target);
        } else {
            LivingEntity livingEntity = entity;
            if (livingEntity == null) {
                throw new NullPointerException("null cannot be cast to non-null type org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity");
            }
            EntityLiving entityLiving = ((CraftLivingEntity)livingEntity).getHandle();
            if (entityLiving == null) {
                throw new NullPointerException("null cannot be cast to non-null type net.minecraft.server.v1_12_R1.EntityInsentient");
            }
            LivingEntity livingEntity2 = target;
            if (livingEntity2 == null) {
                throw new NullPointerException("null cannot be cast to non-null type org.bukkit.craftbukkit.v1_12_R1.entity.CraftLivingEntity");
            }
            ((EntityInsentient)entityLiving).setGoalTarget(((CraftLivingEntity)livingEntity2).getHandle(), EntityTargetEvent.TargetReason.CUSTOM, true);
        }
    }

    @Override
    public void setFallingBlockHurtEntities(@NotNull FallingBlock block, float damage, int max) {
        Intrinsics.checkNotNullParameter(block, "block");
        EntityFallingBlock efb = ((CraftFallingBlock)block).getHandle();
        try {
            block.setHurtEntities(true);
            Field field = this.entityFallingBlockFallHurtAmountField;
            Intrinsics.checkNotNull(field);
            field.setFloat(efb, damage);
            Field field2 = this.entityFallingBlockFallHurtMaxField;
            Intrinsics.checkNotNull(field2);
            field2.setInt(efb, max);
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void playDragonDeathEffect(@NotNull Location location) {
        Intrinsics.checkNotNullParameter(location, "location");
        org.bukkit.World world = location.getWorld();
        if (world == null) {
            throw new NullPointerException("null cannot be cast to non-null type org.bukkit.craftbukkit.v1_12_R1.CraftWorld");
        }
        EntityEnderDragon dragon = new EntityEnderDragon((World)((CraftWorld)world).getHandle());
        dragon.setPositionRotation(location.getX(), location.getY(), location.getZ(), location.getYaw(), 0.0f);
        PacketPlayOutSpawnEntityLiving packet24 = new PacketPlayOutSpawnEntityLiving((EntityLiving)dragon);
        PacketPlayOutEntityStatus packet38 = new PacketPlayOutEntityStatus((net.minecraft.server.v1_12_R1.Entity)dragon, (byte)3);
        int[] nArray = new int[1];
        CraftEntity craftEntity = dragon.getBukkitEntity();
        Intrinsics.checkNotNullExpressionValue(craftEntity, "dragon.bukkitEntity");
        nArray[0] = craftEntity.getEntityId();
        PacketPlayOutEntityDestroy packet29 = new PacketPlayOutEntityDestroy(nArray);
        BoundingBox box = new BoundingBox(location, 64.0);
        ArrayList<Player> players = new ArrayList<Player>();
        org.bukkit.World world2 = location.getWorld();
        Intrinsics.checkNotNull(world2);
        for (Player player : world2.getPlayers()) {
            if (!box.contains((Entity)player)) continue;
            players.add(player);
            Player player2 = player;
            if (player2 == null) {
                throw new NullPointerException("null cannot be cast to non-null type org.bukkit.craftbukkit.v1_12_R1.entity.CraftPlayer");
            }
            ((CraftPlayer)player2).getHandle().playerConnection.sendPacket((Packet)packet24);
            ((CraftPlayer)player).getHandle().playerConnection.sendPacket((Packet)packet38);
        }
        MagicSpells.scheduleDelayedTask(new Runnable(players, packet29){
            final /* synthetic */ ArrayList $players;
            final /* synthetic */ PacketPlayOutEntityDestroy $packet29;

            public final void run() {
                Iterator<E> iterator2 = this.$players.iterator();
                while (iterator2.hasNext()) {
                    Player player;
                    Player player2 = player = (Player)iterator2.next();
                    Intrinsics.checkNotNullExpressionValue(player2, "player");
                    if (!player2.isValid()) continue;
                    ((CraftPlayer)player).getHandle().playerConnection.sendPacket((Packet)this.$packet29);
                }
            }
            {
                this.$players = arrayList;
                this.$packet29 = packetPlayOutEntityDestroy;
            }
        }, 250);
    }

    @Override
    public void setKiller(@NotNull LivingEntity entity, @NotNull Player killer) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        Intrinsics.checkNotNullParameter(killer, "killer");
        ((CraftLivingEntity)entity).getHandle().killer = (EntityHuman)((CraftPlayer)killer).getHandle();
    }

    @Override
    public void addAILookAtPlayer(@NotNull LivingEntity entity, int range) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        try {
            Field goalsField;
            EntityLiving entityLiving = ((CraftLivingEntity)entity).getHandle();
            if (entityLiving == null) {
                throw new NullPointerException("null cannot be cast to non-null type net.minecraft.server.v1_12_R1.EntityInsentient");
            }
            EntityInsentient ev = (EntityInsentient)entityLiving;
            Field field = goalsField = EntityInsentient.class.getDeclaredField("goalSelector");
            Intrinsics.checkNotNullExpressionValue(field, "goalsField");
            field.setAccessible(true);
            Object object = goalsField.get(ev);
            if (object == null) {
                throw new NullPointerException("null cannot be cast to non-null type net.minecraft.server.v1_12_R1.PathfinderGoalSelector");
            }
            PathfinderGoalSelector goals = (PathfinderGoalSelector)object;
            goals.a(1, (PathfinderGoal)new PathfinderGoalLookAtPlayer(ev, EntityHuman.class, (float)range, 1.0f));
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void setClientVelocity(@NotNull Player player, @NotNull Vector velocity) {
        Intrinsics.checkNotNullParameter(player, "player");
        Intrinsics.checkNotNullParameter(velocity, "velocity");
        PacketPlayOutEntityVelocity packet = new PacketPlayOutEntityVelocity(player.getEntityId(), velocity.getX(), velocity.getY(), velocity.getZ());
        ((CraftPlayer)player).getHandle().playerConnection.sendPacket((Packet)packet);
    }

    @Override
    public double getAbsorptionHearts(@NotNull LivingEntity entity) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        EntityLiving entityLiving = ((CraftLivingEntity)entity).getHandle();
        Intrinsics.checkNotNullExpressionValue(entityLiving, "(entity as CraftLivingEntity).handle");
        return entityLiving.getAbsorptionHearts();
    }

    @Override
    public void setAbsorptionHearts(@NotNull LivingEntity entity, double amount) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        EntityLiving entityLiving = ((CraftLivingEntity)entity).getHandle();
        Intrinsics.checkNotNullExpressionValue(entityLiving, "(entity as CraftLivingEntity).handle");
        entityLiving.setAbsorptionHearts((float)amount);
    }

    @Override
    @NotNull
    public String getSkinData(@NotNull Player player) {
        Intrinsics.checkNotNullParameter(player, "player");
        EntityPlayer entityPlayer = ((CraftPlayer)player).getHandle();
        Intrinsics.checkNotNullExpressionValue(entityPlayer, "(player as CraftPlayer).handle");
        GameProfile gameProfile = entityPlayer.getProfile();
        Intrinsics.checkNotNullExpressionValue(gameProfile, "(player as CraftPlayer).handle.profile");
        Collection collection = gameProfile.getProperties().get((Object)"textures");
        Intrinsics.checkNotNullExpressionValue(collection, "(player as CraftPlayer).\u2026roperties.get(\"textures\")");
        Property latestSkin = (Property)CollectionsKt.first(collection);
        StringBuilder stringBuilder = new StringBuilder().append("Skin: ");
        Property property = latestSkin;
        Intrinsics.checkNotNullExpressionValue(property, "latestSkin");
        return stringBuilder.append(property.getValue()).append("\nSignature: ").append(latestSkin.getSignature()).toString();
    }

    @Override
    public void setTexture(@NotNull SkullMeta meta, @NotNull String texture, @NotNull String signature) {
        Intrinsics.checkNotNullParameter(meta, "meta");
        Intrinsics.checkNotNullParameter(texture, "texture");
        Intrinsics.checkNotNullParameter(signature, "signature");
        if (SafetyCheckUtils.areAnyNull(this.craftMetaSkullProfileField)) {
            return;
        }
        try {
            Field field = this.craftMetaSkullProfileField;
            Intrinsics.checkNotNull(field);
            Object object = field.get(meta);
            if (object == null) {
                throw new NullPointerException("null cannot be cast to non-null type com.mojang.authlib.GameProfile");
            }
            GameProfile profile = (GameProfile)object;
            this.setTexture(profile, texture, signature);
            Field field2 = this.craftMetaSkullProfileField;
            Intrinsics.checkNotNull(field2);
            field2.set(meta, profile);
        }
        catch (SecurityException e) {
            MagicSpells.handleException(e);
        }
        catch (IllegalArgumentException e) {
            MagicSpells.handleException(e);
        }
        catch (IllegalAccessException e) {
            MagicSpells.handleException(e);
        }
    }

    @Override
    public void setSkin(@NotNull Player player, @NotNull String skin, @NotNull String signature) {
        Intrinsics.checkNotNullParameter(player, "player");
        Intrinsics.checkNotNullParameter(skin, "skin");
        Intrinsics.checkNotNullParameter(signature, "signature");
        CraftPlayer craftPlayer = (CraftPlayer)player;
        GameProfile gameProfile = craftPlayer.getProfile();
        Intrinsics.checkNotNullExpressionValue(gameProfile, "craftPlayer.profile");
        this.setTexture(gameProfile, skin, signature);
    }

    @Override
    @NotNull
    public String colorize(@Nullable String message) {
        String string = ChatColor.translateAlternateColorCodes((char)'&', (String)String.valueOf(message));
        Intrinsics.checkNotNullExpressionValue(string, "org.bukkit.ChatColor.tra\u2026('&', message.toString())");
        return string;
    }

    /*
     * Enabled aggressive block sorting
     */
    private final GameProfile setTexture(GameProfile profile, String texture, String signature) {
        if (signature != null) {
            CharSequence charSequence = signature;
            boolean bl = false;
            if (!(charSequence.length() == 0)) {
                profile.getProperties().put((Object)"textures", (Object)new Property("textures", texture, signature));
                return profile;
            }
        }
        profile.getProperties().put((Object)"textures", (Object)new Property("textures", texture));
        return profile;
    }

    @Override
    public void setTexture(@NotNull SkullMeta meta, @NotNull String texture, @NotNull String signature, @Nullable String uuid, @NotNull OfflinePlayer offlinePlayer) {
        Intrinsics.checkNotNullParameter(meta, "meta");
        Intrinsics.checkNotNullParameter(texture, "texture");
        Intrinsics.checkNotNullParameter(signature, "signature");
        Intrinsics.checkNotNullParameter(offlinePlayer, "offlinePlayer");
        if (SafetyCheckUtils.areAnyNull(this.craftMetaSkullProfileField)) {
            return;
        }
        try {
            GameProfile profile = new GameProfile(uuid != null ? UUID.fromString(uuid) : null, offlinePlayer.getName());
            this.setTexture(profile, texture, signature);
            Field field = this.craftMetaSkullProfileField;
            Intrinsics.checkNotNull(field);
            field.set(meta, profile);
        }
        catch (SecurityException e) {
            MagicSpells.handleException(e);
        }
        catch (IllegalArgumentException e) {
            MagicSpells.handleException(e);
        }
        catch (IllegalAccessException e) {
            MagicSpells.handleException(e);
        }
    }

    private final NBTTagCompound getNBTTag(ItemStack item) {
        net.minecraft.server.v1_12_R1.ItemStack itemStack = CraftItemStack.asNMSCopy((ItemStack)item);
        Intrinsics.checkNotNullExpressionValue(itemStack, "CraftItemStack.asNMSCopy(item)");
        net.minecraft.server.v1_12_R1.ItemStack itemNms = itemStack;
        NBTTagCompound nBTTagCompound = itemNms.hasTag() ? itemNms.getTag() : new NBTTagCompound();
        if (nBTTagCompound == null) {
            throw new NullPointerException("null cannot be cast to non-null type net.minecraft.server.v1_12_R1.NBTTagCompound");
        }
        return nBTTagCompound;
    }

    @Override
    @NotNull
    public ItemStack setNBTString(@NotNull ItemStack item, @NotNull String key, @NotNull String value) {
        Intrinsics.checkNotNullParameter(item, "item");
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(value, "value");
        NBTTagCompound tag = this.getNBTTag(item);
        tag.setString(key, value);
        net.minecraft.server.v1_12_R1.ItemStack itemStack = CraftItemStack.asNMSCopy((ItemStack)item);
        Intrinsics.checkNotNullExpressionValue(itemStack, "CraftItemStack.asNMSCopy(item)");
        net.minecraft.server.v1_12_R1.ItemStack itemNms = itemStack;
        itemNms.setTag(tag);
        ItemStack itemStack2 = CraftItemStack.asBukkitCopy((net.minecraft.server.v1_12_R1.ItemStack)itemNms);
        Intrinsics.checkNotNullExpressionValue(itemStack2, "CraftItemStack.asBukkitCopy(itemNms)");
        return itemStack2;
    }

    @Override
    @NotNull
    public String getNBTString(@NotNull ItemStack item, @NotNull String key) {
        Intrinsics.checkNotNullParameter(item, "item");
        Intrinsics.checkNotNullParameter(key, "key");
        String string = this.getNBTTag(item).getString(key);
        Intrinsics.checkNotNullExpressionValue(string, "getNBTTag(item).getString(key)");
        return string;
    }

    @Override
    public void setInventoryTitle(@NotNull Player player, @NotNull String title, int size) {
        Intrinsics.checkNotNullParameter(player, "player");
        Intrinsics.checkNotNullParameter(title, "title");
        EntityPlayer entityPlayer = ((CraftPlayer)player).getHandle();
        PacketPlayOutOpenWindow packet = new PacketPlayOutOpenWindow(entityPlayer.activeContainer.windowId, "minecraft:chest", (IChatBaseComponent)new ChatMessage(title, new Object[0]), size);
        entityPlayer.playerConnection.sendPacket((Packet)packet);
        entityPlayer.updateInventory(entityPlayer.activeContainer);
    }

    @Override
    @Nullable
    public Recipe createCookingRecipe(@NotNull String type, @NotNull NamespacedKey namespaceKey, @NotNull String group, @NotNull ItemStack result, @NotNull Material ingredient, float experience, int cookingTime) {
        Intrinsics.checkNotNullParameter(type, "type");
        Intrinsics.checkNotNullParameter(namespaceKey, "namespaceKey");
        Intrinsics.checkNotNullParameter(group, "group");
        Intrinsics.checkNotNullParameter(result, "result");
        Intrinsics.checkNotNullParameter(ingredient, "ingredient");
        return null;
    }

    @Override
    @Nullable
    public Recipe createStonecutterRecipe(@NotNull NamespacedKey namespaceKey, @NotNull String group, @NotNull ItemStack result, @NotNull Material ingredient) {
        Intrinsics.checkNotNullParameter(namespaceKey, "namespaceKey");
        Intrinsics.checkNotNullParameter(group, "group");
        Intrinsics.checkNotNullParameter(result, "result");
        Intrinsics.checkNotNullParameter(ingredient, "ingredient");
        return null;
    }

    @Override
    @Nullable
    public Recipe createSmithingRecipe(@NotNull NamespacedKey namespaceKey, @NotNull ItemStack result, @NotNull Material base, @NotNull Material addition) {
        Intrinsics.checkNotNullParameter(namespaceKey, "namespaceKey");
        Intrinsics.checkNotNullParameter(result, "result");
        Intrinsics.checkNotNullParameter(base, "base");
        Intrinsics.checkNotNullParameter(addition, "addition");
        return null;
    }

    @Override
    public void sendActionBarMessage(@NotNull Player player, @Nullable String message) {
        Intrinsics.checkNotNullParameter(player, "player");
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent(message));
    }

    @Override
    public int getCustomModelData(@Nullable ItemMeta meta) {
        String string = "Not yet implemented";
        boolean bl = false;
        throw (Throwable)new NotImplementedError("An operation is not implemented: " + string);
    }

    public VolatileCode1_12_R1() {
        try {
            Field field = this.entityFallingBlockFallHurtAmountField = EntityFallingBlock.class.getDeclaredField("fallHurtAmount");
            Intrinsics.checkNotNull(field);
            field.setAccessible(true);
            Field field2 = this.entityFallingBlockFallHurtMaxField = EntityFallingBlock.class.getDeclaredField("fallHurtMax");
            Intrinsics.checkNotNull(field2);
            field2.setAccessible(true);
            this.craftMetaSkullClass = Class.forName("org.bukkit.craftbukkit.v1_12_R1.inventory.CraftMetaSkull");
            Class<?> clazz = this.craftMetaSkullClass;
            Intrinsics.checkNotNull(clazz);
            Field field3 = this.craftMetaSkullProfileField = clazz.getDeclaredField("profile");
            Intrinsics.checkNotNull(field3);
            field3.setAccessible(true);
        }
        catch (Exception e) {
            MagicSpells.error("THIS OCCURRED WHEN CREATING THE VOLATILE CODE HANDLE FOR 1.13, THE FOLLOWING ERROR IS MOST LIKELY USEFUL IF YOU'RE RUNNING THE LATEST VERSION OF MAGICSPELLS.");
            e.printStackTrace();
        }
    }
}

