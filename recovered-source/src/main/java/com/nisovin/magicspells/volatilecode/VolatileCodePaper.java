/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.destroystokyo.paper.profile.PlayerProfile
 *  com.destroystokyo.paper.profile.ProfileProperty
 *  org.bukkit.Bukkit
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

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.shaded.kotlin.Metadata;
import com.nisovin.magicspells.shaded.kotlin.NotImplementedError;
import com.nisovin.magicspells.shaded.kotlin.collections.CollectionsKt;
import com.nisovin.magicspells.shaded.kotlin.jvm.internal.Intrinsics;
import com.nisovin.magicspells.volatilecode.VolatileCodeHandle;
import com.nisovin.magicspells.volatilecode.VolatileCodePaper;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.Bukkit;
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
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@Metadata(mv={1, 4, 0}, bv={1, 0, 3}, k=1, d1={"\u0000\u00a6\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0004\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0007\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0006\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0001\u00a2\u0006\u0002\u0010\u0003J\u0018\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\tH\u0016J \u0010\n\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\t2\u0006\u0010\f\u001a\u00020\tH\u0016J\u0012\u0010\r\u001a\u00020\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\u000eH\u0016JJ\u0010\u0010\u001a\u00020\u00112\b\u0010\u0012\u001a\u0004\u0018\u00010\u000e2\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u000e2\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001a\u001a\u00020\u001b2\u0006\u0010\u001c\u001a\u00020\tH\u0016J0\u0010\u001d\u001a\u00020\u001e2\u0006\u0010\u0006\u001a\u00020\u001f2\u0006\u0010 \u001a\u00020!2\u0006\u0010\"\u001a\u00020\u001b2\u0006\u0010#\u001a\u00020\u001e2\u0006\u0010$\u001a\u00020\u001eH\u0016J0\u0010%\u001a\u00020\u00112\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010&\u001a\u0004\u0018\u00010\u00192\b\u0010'\u001a\u0004\u0018\u00010\u0019H\u0016J0\u0010(\u001a\u00020\u00112\b\u0010\u0013\u001a\u0004\u0018\u00010\u00142\b\u0010\u0015\u001a\u0004\u0018\u00010\u000e2\b\u0010\u0016\u001a\u0004\u0018\u00010\u00172\b\u0010\u0018\u001a\u0004\u0018\u00010\u0019H\u0016J \u0010)\u001a\u00020\u00052\u0006\u0010*\u001a\u00020+2\u0006\u0010,\u001a\u00020!2\u0006\u0010-\u001a\u00020\u001bH\u0016J\u0010\u0010.\u001a\u00020/2\u0006\u0010\u0006\u001a\u00020\u0007H\u0016J\u0012\u00100\u001a\u00020\t2\b\u00101\u001a\u0004\u0018\u000102H\u0016J\u001a\u00103\u001a\u0004\u0018\u00010\u000e2\u0006\u00104\u001a\u00020\u00172\u0006\u00105\u001a\u00020\u000eH\u0016J\u0010\u00106\u001a\u00020\u000e2\u0006\u00107\u001a\u000208H\u0016J\u0010\u00109\u001a\u00020\u00052\u0006\u0010 \u001a\u00020!H\u0016J\u001a\u0010:\u001a\u00020\u00052\u0006\u00107\u001a\u0002082\b\u0010\u000f\u001a\u0004\u0018\u00010\u000eH\u0016J \u0010;\u001a\u00020\u00052\u0006\u00107\u001a\u0002082\u0006\u0010<\u001a\u00020\t2\u0006\u00104\u001a\u00020\u0017H\u0016J\u0018\u0010=\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010>\u001a\u00020/H\u0016J\u0018\u0010?\u001a\u00020\u00052\u0006\u00107\u001a\u0002082\u0006\u0010@\u001a\u00020AH\u0016J \u0010B\u001a\u00020\u00052\u0006\u00107\u001a\u0002082\u0006\u0010C\u001a\u00020\t2\u0006\u0010D\u001a\u00020\u001bH\u0016J \u0010E\u001a\u00020\u00052\u0006\u0010F\u001a\u00020G2\u0006\u0010H\u001a\u00020\u001b2\u0006\u0010I\u001a\u00020\tH\u0016J \u0010J\u001a\u00020\u00052\u0006\u00107\u001a\u0002082\u0006\u0010K\u001a\u00020\u000e2\u0006\u0010\"\u001a\u00020\tH\u0016J\u0018\u0010L\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010M\u001a\u000208H\u0016J \u0010N\u001a\u00020\u00172\u0006\u00104\u001a\u00020\u00172\u0006\u00105\u001a\u00020\u000e2\u0006\u0010O\u001a\u00020\u000eH\u0016J \u0010P\u001a\u00020\u00052\u0006\u00107\u001a\u0002082\u0006\u0010Q\u001a\u00020\u000e2\u0006\u0010R\u001a\u00020\u000eH\u0016J\u001c\u0010S\u001a\u00020\u00052\b\u0010\u0006\u001a\u0004\u0018\u00010\u00072\b\u0010T\u001a\u0004\u0018\u00010\u0007H\u0016J\"\u0010U\u001a\u00020V2\u0006\u0010W\u001a\u00020V2\u0006\u0010X\u001a\u00020\u000e2\b\u0010R\u001a\u0004\u0018\u00010\u000eH\u0002J2\u0010U\u001a\u00020\u00052\u0006\u00101\u001a\u00020Y2\u0006\u0010X\u001a\u00020\u000e2\u0006\u0010R\u001a\u00020\u000e2\b\u0010Z\u001a\u0004\u0018\u00010\u000e2\u0006\u0010[\u001a\u00020\\H\u0016J&\u0010U\u001a\u00020\u00052\b\u00101\u001a\u0004\u0018\u00010Y2\b\u0010X\u001a\u0004\u0018\u00010\u000e2\b\u0010R\u001a\u0004\u0018\u00010\u000eH\u0016J(\u0010]\u001a\u00020\u001e2\u0006\u0010T\u001a\u00020!2\u0006\u0010^\u001a\u00020\u00072\u0006\u0010_\u001a\u00020\u001b2\u0006\u0010#\u001a\u00020\u001eH\u0016R\u000e\u0010\u0002\u001a\u00020\u0001X\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006`"}, d2={"Lcom/nisovin/magicspells/volatilecode/VolatileCodePaper;", "Lcom/nisovin/magicspells/volatilecode/VolatileCodeHandle;", "parent", "(Lcom/nisovin/magicspells/volatilecode/VolatileCodeHandle;)V", "addAILookAtPlayer", "", "entity", "Lorg/bukkit/entity/LivingEntity;", "range", "", "addPotionGraphicalEffect", "color", "duration", "colorize", "", "message", "createCookingRecipe", "Lorg/bukkit/inventory/Recipe;", "type", "namespaceKey", "Lorg/bukkit/NamespacedKey;", "group", "result", "Lorg/bukkit/inventory/ItemStack;", "ingredient", "Lorg/bukkit/Material;", "experience", "", "cookingTime", "createExplosionByEntity", "", "Lorg/bukkit/entity/Entity;", "location", "Lorg/bukkit/Location;", "size", "fire", "breakBlocks", "createSmithingRecipe", "base", "addition", "createStonecutterRecipe", "creaturePathToLoc", "creature", "Lorg/bukkit/entity/Creature;", "loc", "speed", "getAbsorptionHearts", "", "getCustomModelData", "meta", "Lorg/bukkit/inventory/meta/ItemMeta;", "getNBTString", "item", "key", "getSkinData", "player", "Lorg/bukkit/entity/Player;", "playDragonDeathEffect", "sendActionBarMessage", "sendFakeSlotUpdate", "slot", "setAbsorptionHearts", "double", "setClientVelocity", "velocity", "Lorg/bukkit/util/Vector;", "setExperienceBar", "level", "percent", "setFallingBlockHurtEntities", "block", "Lorg/bukkit/entity/FallingBlock;", "damage", "max", "setInventoryTitle", "title", "setKiller", "killer", "setNBTString", "value", "setSkin", "skin", "signature", "setTarget", "target", "setTexture", "Lcom/destroystokyo/paper/profile/PlayerProfile;", "profile", "texture", "Lorg/bukkit/inventory/meta/SkullMeta;", "uuid", "offlinePlayer", "Lorg/bukkit/OfflinePlayer;", "simulateTnt", "source", "explosionSize", "MagicSpells"})
public final class VolatileCodePaper
implements VolatileCodeHandle {
    private final VolatileCodeHandle parent;

    @Override
    public void creaturePathToLoc(@NotNull Creature creature, @NotNull Location loc, float speed) {
        Intrinsics.checkNotNullParameter(creature, "creature");
        Intrinsics.checkNotNullParameter(loc, "loc");
        this.parent.creaturePathToLoc(creature, loc, speed);
    }

    @Override
    @Nullable
    public String getNBTString(@NotNull ItemStack item, @NotNull String key) {
        Intrinsics.checkNotNullParameter(item, "item");
        Intrinsics.checkNotNullParameter(key, "key");
        return this.parent.getNBTString(item, key);
    }

    @Override
    public boolean simulateTnt(@NotNull Location target, @NotNull LivingEntity source, float explosionSize, boolean fire) {
        Intrinsics.checkNotNullParameter(target, "target");
        Intrinsics.checkNotNullParameter(source, "source");
        return this.parent.simulateTnt(target, source, explosionSize, fire);
    }

    @Override
    public boolean createExplosionByEntity(@NotNull Entity entity, @NotNull Location location, float size, boolean fire, boolean breakBlocks) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        Intrinsics.checkNotNullParameter(location, "location");
        return this.parent.createExplosionByEntity(entity, location, size, fire, breakBlocks);
    }

    @Override
    public void setTarget(@Nullable LivingEntity entity, @Nullable LivingEntity target) {
        this.parent.setTarget(entity, target);
    }

    @Override
    public void addPotionGraphicalEffect(@NotNull LivingEntity entity, int color, int duration) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        this.parent.addPotionGraphicalEffect(entity, color, duration);
    }

    @Override
    public double getAbsorptionHearts(@NotNull LivingEntity entity) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        return this.parent.getAbsorptionHearts(entity);
    }

    @Override
    public void setTexture(@Nullable SkullMeta meta, @Nullable String texture, @Nullable String signature) {
        SkullMeta skullMeta = meta;
        Object object = skullMeta != null ? skullMeta.getPlayerProfile() : null;
        Intrinsics.checkNotNull(object);
        Intrinsics.checkNotNullExpressionValue(object, "meta?.playerProfile!!");
        PlayerProfile profile = object;
        String string = texture;
        if (string != null) {
            String string2 = string;
            boolean bl = false;
            boolean bl2 = false;
            String it = string2;
            boolean bl3 = false;
            this.setTexture(profile, it, signature);
        }
        meta.setPlayerProfile(profile);
    }

    @Override
    public void setTexture(@NotNull SkullMeta meta, @NotNull String texture, @NotNull String signature, @Nullable String uuid, @NotNull OfflinePlayer offlinePlayer) {
        Intrinsics.checkNotNullParameter(meta, "meta");
        Intrinsics.checkNotNullParameter(texture, "texture");
        Intrinsics.checkNotNullParameter(signature, "signature");
        Intrinsics.checkNotNullParameter(offlinePlayer, "offlinePlayer");
        try {
            PlayerProfile profile;
            PlayerProfile playerProfile = profile = Bukkit.createProfile((UUID)(uuid != null ? UUID.fromString(uuid) : null), (String)offlinePlayer.getName());
            Intrinsics.checkNotNullExpressionValue(playerProfile, "profile");
            this.setTexture(playerProfile, texture, signature);
            meta.setPlayerProfile(profile);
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

    private final PlayerProfile setTexture(PlayerProfile profile, String texture, String signature) {
        CharSequence charSequence = signature;
        boolean bl = false;
        boolean bl2 = false;
        if (charSequence == null || charSequence.length() == 0) {
            profile.setProperty(new ProfileProperty("textures", texture));
        } else {
            profile.setProperty(new ProfileProperty("textures", texture, signature));
        }
        return profile;
    }

    @Override
    public void addAILookAtPlayer(@NotNull LivingEntity entity, int range) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        this.parent.addAILookAtPlayer(entity, range);
    }

    @Override
    public void setExperienceBar(@NotNull Player player, int level, float percent) {
        Intrinsics.checkNotNullParameter(player, "player");
        this.parent.setExperienceBar(player, level, percent);
    }

    @Override
    @NotNull
    public String getSkinData(@NotNull Player player) {
        List skins2;
        Intrinsics.checkNotNullParameter(player, "player");
        PlayerProfile playerProfile = player.getPlayerProfile();
        Intrinsics.checkNotNullExpressionValue(playerProfile, "player.playerProfile");
        List list = skins2 = playerProfile.getProperties().stream().filter(getSkinData.skins.1.INSTANCE).collect(Collectors.toList());
        Intrinsics.checkNotNullExpressionValue(list, "skins");
        ProfileProperty latestSkin = (ProfileProperty)CollectionsKt.first(list);
        StringBuilder stringBuilder = new StringBuilder().append("Skin: ");
        ProfileProperty profileProperty = latestSkin;
        Intrinsics.checkNotNullExpressionValue(profileProperty, "latestSkin");
        return stringBuilder.append(profileProperty.getValue()).append("\nSignature: ").append(latestSkin.getSignature()).toString();
    }

    @Override
    public void setClientVelocity(@NotNull Player player, @NotNull Vector velocity) {
        Intrinsics.checkNotNullParameter(player, "player");
        Intrinsics.checkNotNullParameter(velocity, "velocity");
        this.parent.setClientVelocity(player, velocity);
    }

    @Override
    public void playDragonDeathEffect(@NotNull Location location) {
        Intrinsics.checkNotNullParameter(location, "location");
        this.parent.playDragonDeathEffect(location);
    }

    @Override
    public void setSkin(@NotNull Player player, @NotNull String skin, @NotNull String signature) {
        Intrinsics.checkNotNullParameter(player, "player");
        Intrinsics.checkNotNullParameter(skin, "skin");
        Intrinsics.checkNotNullParameter(signature, "signature");
        PlayerProfile playerProfile = player.getPlayerProfile();
        Intrinsics.checkNotNullExpressionValue(playerProfile, "player.playerProfile");
        this.setTexture(playerProfile, skin, signature);
    }

    @Override
    @NotNull
    public String colorize(@Nullable String message) {
        String string = this.parent.colorize(message);
        Intrinsics.checkNotNullExpressionValue(string, "parent.colorize(message)");
        return string;
    }

    @Override
    public void sendFakeSlotUpdate(@NotNull Player player, int slot, @NotNull ItemStack item) {
        Intrinsics.checkNotNullParameter(player, "player");
        Intrinsics.checkNotNullParameter(item, "item");
        this.parent.sendFakeSlotUpdate(player, slot, item);
    }

    @Override
    public void setKiller(@NotNull LivingEntity entity, @NotNull Player killer) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        Intrinsics.checkNotNullParameter(killer, "killer");
        entity.setKiller(killer);
    }

    @Override
    @NotNull
    public ItemStack setNBTString(@NotNull ItemStack item, @NotNull String key, @NotNull String value) {
        Intrinsics.checkNotNullParameter(item, "item");
        Intrinsics.checkNotNullParameter(key, "key");
        Intrinsics.checkNotNullParameter(value, "value");
        ItemStack itemStack = this.parent.setNBTString(item, key, value);
        Intrinsics.checkNotNullExpressionValue(itemStack, "parent.setNBTString(item, key, value)");
        return itemStack;
    }

    @Override
    public void setFallingBlockHurtEntities(@NotNull FallingBlock block, float damage, int max) {
        Intrinsics.checkNotNullParameter(block, "block");
        this.parent.setFallingBlockHurtEntities(block, damage, max);
    }

    @Override
    public void setAbsorptionHearts(@NotNull LivingEntity entity, double d) {
        Intrinsics.checkNotNullParameter(entity, "entity");
        this.parent.setAbsorptionHearts(entity, d);
    }

    @Override
    public void setInventoryTitle(@NotNull Player player, @NotNull String title, int size) {
        Intrinsics.checkNotNullParameter(player, "player");
        Intrinsics.checkNotNullParameter(title, "title");
        this.parent.setInventoryTitle(player, title, size);
    }

    @Override
    @NotNull
    public Recipe createCookingRecipe(@Nullable String type, @Nullable NamespacedKey namespaceKey, @Nullable String group, @Nullable ItemStack result, @Nullable Material ingredient, float experience, int cookingTime) {
        Recipe recipe = this.parent.createCookingRecipe(type, namespaceKey, group, result, ingredient, experience, cookingTime);
        Intrinsics.checkNotNullExpressionValue(recipe, "parent.createCookingReci\u2026 experience, cookingTime)");
        return recipe;
    }

    @Override
    @NotNull
    public Recipe createStonecutterRecipe(@Nullable NamespacedKey namespaceKey, @Nullable String group, @Nullable ItemStack result, @Nullable Material ingredient) {
        Recipe recipe = this.parent.createStonecutterRecipe(namespaceKey, group, result, ingredient);
        Intrinsics.checkNotNullExpressionValue(recipe, "parent.createStonecutter\u2026roup, result, ingredient)");
        return recipe;
    }

    @Override
    @NotNull
    public Recipe createSmithingRecipe(@Nullable NamespacedKey namespaceKey, @Nullable ItemStack result, @Nullable Material base, @Nullable Material addition) {
        Recipe recipe = this.parent.createSmithingRecipe(namespaceKey, result, base, addition);
        Intrinsics.checkNotNullExpressionValue(recipe, "parent.createSmithingRec\u2026, result, base, addition)");
        return recipe;
    }

    @Override
    public void sendActionBarMessage(@NotNull Player player, @Nullable String message) {
        Intrinsics.checkNotNullParameter(player, "player");
        String string = message;
        Intrinsics.checkNotNull(string);
        player.sendActionBar(string);
    }

    @Override
    public int getCustomModelData(@Nullable ItemMeta meta) {
        String string = "Not yet implemented";
        boolean bl = false;
        throw (Throwable)new NotImplementedError("An operation is not implemented: " + string);
    }

    public VolatileCodePaper(@NotNull VolatileCodeHandle parent) {
        Intrinsics.checkNotNullParameter(parent, "parent");
        this.parent = parent;
    }
}

