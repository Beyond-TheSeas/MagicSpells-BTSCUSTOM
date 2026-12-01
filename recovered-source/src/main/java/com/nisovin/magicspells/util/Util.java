/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Color
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.Particle
 *  org.bukkit.attribute.Attribute
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.inventory.meta.SpawnEggMeta
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.handlers.PotionEffectHandler;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import com.nisovin.magicspells.util.BooleanUtils;
import com.nisovin.magicspells.util.CastUtil;
import com.nisovin.magicspells.util.ParticleUtil;
import com.nisovin.magicspells.util.SpellReagents;
import com.nisovin.magicspells.util.magicitems.MagicItemData;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.udojava.evalex.Expression;
import java.io.File;
import java.io.FileOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URL;
import java.nio.channels.Channels;
import java.nio.channels.ReadableByteChannel;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.SpawnEggMeta;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;
import party.folf.magicspells1_12.FDamageable;

public class Util {
    private static final Random random = new Random();
    static Map<String, EntityType> entityTypeMap = new HashMap<String, EntityType>();
    private static final Map<String, String> uniqueIds;

    public static int getRandomInt(int bound) {
        return random.nextInt(bound);
    }

    public static Material getMaterial(String name) {
        Material material = Material.getMaterial((String)(name = name.toUpperCase()));
        if (material == null) {
            material = Material.matchMaterial((String)name);
        }
        return material;
    }

    public static PotionEffect buildPotionEffect(String effectString) {
        String[] data = effectString.split(" ");
        PotionEffectType t = PotionEffectHandler.getPotionEffectType(data[0]);
        if (t == null) {
            MagicSpells.error('\'' + data[0] + "' could not be connected to a potion effect type");
            return null;
        }
        int level = 0;
        if (data.length > 1) {
            try {
                level = Integer.parseInt(data[1]);
            }
            catch (NumberFormatException ex) {
                DebugHandler.debugNumberFormat(ex);
            }
        }
        int duration = 600;
        if (data.length > 2) {
            try {
                duration = Integer.parseInt(data[2]);
            }
            catch (NumberFormatException ex) {
                DebugHandler.debugNumberFormat(ex);
            }
        }
        boolean ambient = data.length > 3 && (BooleanUtils.isYes(data[3]) || data[3].equalsIgnoreCase("ambient"));
        return new PotionEffect(t, duration, level, ambient);
    }

    public static PotionEffect buildSuspiciousStewPotionEffect(String effectString) {
        String[] data = effectString.split(" ");
        PotionEffectType t = PotionEffectHandler.getPotionEffectType(data[0]);
        if (t == null) {
            MagicSpells.error('\'' + data[0] + "' could not be connected to a potion effect type");
            return null;
        }
        int duration = 600;
        if (data.length > 1) {
            try {
                duration = Integer.parseInt(data[1]);
            }
            catch (NumberFormatException ex) {
                DebugHandler.debugNumberFormat(ex);
            }
        }
        return new PotionEffect(t, duration, 0, true);
    }

    public static Color[] getColorsFromString(String str) {
        int[] colors = new int[]{0xFF0000};
        String[] args2 = str.replace(" ", "").split(",");
        if (args2.length > 0) {
            colors = new int[args2.length];
            for (int i = 0; i < colors.length; ++i) {
                try {
                    colors[i] = Integer.parseInt(args2[i], 16);
                    continue;
                }
                catch (NumberFormatException e) {
                    colors[i] = 0;
                }
            }
        }
        Color[] c = new Color[colors.length];
        for (int i = 0; i < colors.length; ++i) {
            c[i] = Color.fromRGB((int)colors[i]);
        }
        return c;
    }

    public static boolean isLoreData(String line) {
        if (line == null) {
            return false;
        }
        line = Util.decolorize(line);
        return line.startsWith("MS$:");
    }

    public static void setLoreData(ItemStack item, String data) {
        ArrayList<String> lore;
        ItemMeta meta = item.getItemMeta();
        if (meta.hasLore()) {
            lore = meta.getLore();
            if (!lore.isEmpty()) {
                for (int i = 0; i < lore.size(); ++i) {
                    if (!Util.isLoreData((String)lore.get(i))) continue;
                    lore.remove(i);
                    break;
                }
            }
        } else {
            lore = new ArrayList<String>();
        }
        lore.add(ChatColor.BLACK.toString() + ChatColor.MAGIC + "MS$:" + data);
        meta.setLore(lore);
        item.setItemMeta(meta);
    }

    public static String getLoreData(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return null;
        }
        if (!meta.hasLore()) {
            return null;
        }
        List lore = meta.getLore();
        if (lore.isEmpty()) {
            return null;
        }
        for (int i = 0; i < lore.size(); ++i) {
            String s = Util.decolorize((String)lore.get(lore.size() - 1));
            if (!s.startsWith("MS$:")) continue;
            return s.substring(4);
        }
        return null;
    }

    public static void removeLoreData(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        if (!meta.hasLore()) {
            return;
        }
        List lore = meta.getLore();
        if (lore.isEmpty()) {
            return;
        }
        boolean removed = false;
        for (int i = 0; i < lore.size(); ++i) {
            String s = Util.decolorize((String)lore.get(i));
            if (!s.startsWith("MS$:")) continue;
            lore.remove(i);
            removed = true;
            break;
        }
        if (removed) {
            if (!lore.isEmpty()) {
                meta.setLore(lore);
            } else {
                meta.setLore(null);
            }
            item.setItemMeta(meta);
        }
    }

    public static EntityType getEntityType(String type) {
        if (type.equalsIgnoreCase("player")) {
            return EntityType.PLAYER;
        }
        return entityTypeMap.get(type.toLowerCase());
    }

    public static PotionEffectType getPotionEffectType(String type) {
        return PotionEffectHandler.getPotionEffectType(type.trim());
    }

    public static Particle getParticle(String type) {
        return ParticleUtil.ParticleEffect.getParticle(type);
    }

    public static CastUtil.CastMode getCastMode(String type) {
        return CastUtil.CastMode.getFromString(type);
    }

    public static void setFacing(Player player, Vector vector) {
        Location loc = player.getLocation();
        Util.setLocationFacingFromVector(loc, vector);
        player.teleport(loc);
    }

    public static void setLocationFacingFromVector(Location location, Vector vector) {
        double yaw = Util.getYawOfVector(vector);
        double pitch = FastMath.toDegrees(-FastMath.asin(vector.getY()));
        location.setYaw((float)yaw);
        location.setPitch((float)pitch);
    }

    public static double getYawOfVector(Vector vector) {
        return FastMath.toDegrees(FastMath.atan2(-vector.getX(), vector.getZ()));
    }

    public static boolean arrayContains(int[] array, int value) {
        for (int i : array) {
            if (i != value) continue;
            return true;
        }
        return false;
    }

    public static boolean arrayContains(String[] array, String value) {
        for (String i : array) {
            if (!Objects.equals(i, value)) continue;
            return true;
        }
        return false;
    }

    public static boolean arrayContains(Object[] array, Object value) {
        for (Object i : array) {
            if (!Objects.equals(i, value)) continue;
            return true;
        }
        return false;
    }

    public static String arrayJoin(String[] array, char with) {
        if (array == null || array.length == 0) {
            return "";
        }
        int len = array.length;
        StringBuilder sb = new StringBuilder(16 + len << 3);
        sb.append(array[0]);
        for (int i = 1; i < len; ++i) {
            sb.append(with);
            sb.append(array[i]);
        }
        return sb.toString();
    }

    public static String listJoin(List<String> list) {
        if (list == null || list.isEmpty()) {
            return "";
        }
        int len = list.size();
        StringBuilder sb = new StringBuilder(len * 12);
        sb.append(list.get(0));
        for (int i = 1; i < len; ++i) {
            sb.append(' ');
            sb.append(list.get(i));
        }
        return sb.toString();
    }

    public static String[] splitParams(String string, int max) {
        String[] words = string.trim().split(" ");
        if (words.length <= 1) {
            return words;
        }
        ArrayList<String> list = new ArrayList<String>();
        char quote = ' ';
        String building = "";
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (max > 0 && list.size() == max - 1) {
                if (!building.isEmpty()) {
                    building = building + " ";
                }
                building = building + word;
                continue;
            }
            if (quote == ' ') {
                if (word.length() == 1 || word.charAt(0) != '\"' && word.charAt(0) != '\'') {
                    list.add(word);
                    continue;
                }
                quote = word.charAt(0);
                if (quote == word.charAt(word.length() - 1)) {
                    quote = ' ';
                    list.add(word.substring(1, word.length() - 1));
                    continue;
                }
                building = word.substring(1);
                continue;
            }
            if (word.charAt(word.length() - 1) == quote) {
                list.add(building + ' ' + word.substring(0, word.length() - 1));
                building = "";
                quote = ' ';
                continue;
            }
            building = building + ' ' + word;
        }
        if (!building.isEmpty()) {
            list.add(building);
        }
        return list.toArray(new String[list.size()]);
    }

    public static String[] splitParams(String string) {
        return Util.splitParams(string, 0);
    }

    public static String[] splitParams(String[] split, int max) {
        return Util.splitParams(Util.arrayJoin(split, ' '), max);
    }

    public static String[] splitParams(String[] split) {
        return Util.splitParams(Util.arrayJoin(split, ' '), 0);
    }

    public static int getItemDurability(ItemStack item) {
        ItemMeta meta = item.getItemMeta();
        return meta == null ? 0 : FDamageable.of(item).getDamage();
    }

    public static boolean removeFromInventory(Inventory inventory, SpellReagents.ReagentItem item) {
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item.getItemStack());
        if (itemData == null) {
            return false;
        }
        int amt = item.getAmount();
        ItemStack[] items = inventory.getContents();
        for (int i = 0; i < items.length; ++i) {
            MagicItemData magicItemData;
            if (items[i] == null || (magicItemData = MagicItems.getMagicItemDataFromItemStack(items[i])) == null || !magicItemData.equals(itemData)) continue;
            if (items[i].getAmount() > amt) {
                items[i].setAmount(items[i].getAmount() - amt);
                amt = 0;
                break;
            }
            if (items[i].getAmount() == amt) {
                items[i] = null;
                amt = 0;
                break;
            }
            amt -= items[i].getAmount();
            items[i] = null;
        }
        if (amt == 0) {
            inventory.setContents(items);
            return true;
        }
        return false;
    }

    public static boolean removeFromInventory(EntityEquipment entityEquipment, SpellReagents.ReagentItem item) {
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item.getItemStack());
        if (itemData == null) {
            return false;
        }
        int amt = item.getAmount();
        ItemStack[] armorContents = entityEquipment.getArmorContents();
        ItemStack[] items = new ItemStack[6];
        System.arraycopy(armorContents, 0, items, 0, 4);
        items[4] = entityEquipment.getItemInMainHand();
        items[5] = entityEquipment.getItemInOffHand();
        for (int i = 0; i < items.length; ++i) {
            MagicItemData magicItemData;
            if (items[i] == null || (magicItemData = MagicItems.getMagicItemDataFromItemStack(items[i])) == null || !magicItemData.equals(itemData)) continue;
            if (items[i].getAmount() > amt) {
                items[i].setAmount(items[i].getAmount() - amt);
                amt = 0;
                break;
            }
            if (items[i].getAmount() == amt) {
                items[i] = null;
                amt = 0;
                break;
            }
            amt -= items[i].getAmount();
            items[i] = null;
        }
        if (amt == 0) {
            ItemStack[] updatedArmorContents = new ItemStack[4];
            System.arraycopy(items, 0, updatedArmorContents, 0, 4);
            entityEquipment.setArmorContents(updatedArmorContents);
            entityEquipment.setItemInMainHand(items[4]);
            entityEquipment.setItemInOffHand(items[5]);
            return true;
        }
        return false;
    }

    public static boolean addToInventory(Inventory inventory, ItemStack item, boolean stackExisting, boolean ignoreMaxStack) {
        MagicItemData itemData = MagicItems.getMagicItemDataFromItemStack(item);
        if (itemData == null) {
            return false;
        }
        int amt = item.getAmount();
        ItemStack[] items = Arrays.copyOf(inventory.getContents(), inventory.getSize());
        if (stackExisting) {
            for (ItemStack itemStack : items) {
                MagicItemData magicItemData;
                if (itemStack == null || (magicItemData = MagicItems.getMagicItemDataFromItemStack(itemStack)) == null || !magicItemData.equals(itemData)) continue;
                if (itemStack.getAmount() + amt <= itemStack.getMaxStackSize()) {
                    itemStack.setAmount(itemStack.getAmount() + amt);
                    amt = 0;
                    break;
                }
                int diff = itemStack.getMaxStackSize() - itemStack.getAmount();
                itemStack.setAmount(itemStack.getMaxStackSize());
                amt -= diff;
            }
        }
        if (amt > 0) {
            for (int i = 0; i < items.length; ++i) {
                if (items[i] != null) continue;
                if (amt > item.getMaxStackSize() && !ignoreMaxStack) {
                    items[i] = item.clone();
                    items[i].setAmount(item.getMaxStackSize());
                    amt -= item.getMaxStackSize();
                    continue;
                }
                items[i] = item.clone();
                items[i].setAmount(amt);
                amt = 0;
                break;
            }
        }
        if (amt == 0) {
            inventory.setContents(items);
            return true;
        }
        return false;
    }

    public static void rotateVector(Vector v, float degrees) {
        double rad = FastMath.toRadians(degrees);
        double sin = FastMath.sin(rad);
        double cos = FastMath.cos(rad);
        double x = v.getX() * cos - v.getZ() * sin;
        double z = v.getX() * sin + v.getZ() * cos;
        v.setX(x);
        v.setZ(z);
    }

    public static Location applyRelativeOffset(Location loc, Vector relativeOffset) {
        return loc.add(Util.rotateVector(relativeOffset, loc));
    }

    public static Vector rotateVector(Vector v, Location location) {
        return Util.rotateVector(v, location.getYaw(), location.getPitch());
    }

    public static Vector rotateVector(Vector v, float yawDegrees, float pitchDegrees) {
        double yaw = FastMath.toRadians(-1.0f * (yawDegrees + 90.0f));
        double pitch = FastMath.toRadians(-pitchDegrees);
        double cosYaw = FastMath.cos(yaw);
        double cosPitch = FastMath.cos(pitch);
        double sinYaw = FastMath.sin(yaw);
        double sinPitch = FastMath.sin(pitch);
        double initialX = v.getX();
        double initialY = v.getY();
        double x = initialX * cosPitch - initialY * sinPitch;
        double y = initialX * sinPitch + initialY * cosPitch;
        double initialZ = v.getZ();
        double z = initialZ * cosYaw - x * sinYaw;
        x = initialZ * sinYaw + x * cosYaw;
        return new Vector(x, y, z);
    }

    public static Location applyAbsoluteOffset(Location loc, Vector offset) {
        return loc.add(offset);
    }

    public static Location applyOffsets(Location loc, Vector relativeOffset, Vector absoluteOffset) {
        return Util.applyAbsoluteOffset(Util.applyRelativeOffset(loc, relativeOffset), absoluteOffset);
    }

    public static Location faceTarget(Location origin, Location target) {
        return origin.setDirection(Util.getVectorToTarget(origin, target));
    }

    public static Vector getVectorToTarget(Location origin, Location target) {
        return target.toVector().subtract(origin.toVector());
    }

    public static boolean downloadFile(String url, File file) {
        try {
            URL website = new URL(url);
            ReadableByteChannel rbc = Channels.newChannel(website.openStream());
            FileOutputStream fos = new FileOutputStream(file);
            fos.getChannel().transferFrom(rbc, 0L, Long.MAX_VALUE);
            fos.close();
            rbc.close();
            return true;
        }
        catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static ItemStack getEggItemForEntityType(EntityType type) {
        Material material = Material.MONSTER_EGG;
        ItemStack stack = new ItemStack(material);
        SpawnEggMeta meta = (SpawnEggMeta)stack.getItemMeta();
        meta.setSpawnedType(type);
        stack.setItemMeta((ItemMeta)meta);
        return stack;
    }

    public static String getUniqueId(Player player) {
        String uid = player.getUniqueId().toString().replace("-", "");
        uniqueIds.put(player.getName(), uid);
        return uid;
    }

    public static String getUniqueId(String playerName) {
        if (uniqueIds.containsKey(playerName)) {
            return uniqueIds.get(playerName);
        }
        Player player = Bukkit.getPlayerExact((String)playerName);
        if (player != null) {
            return Util.getUniqueId(player);
        }
        return null;
    }

    public static String flattenLineBreaks(String raw) {
        return raw.replaceAll("\n", "\\n");
    }

    public static <T> boolean containsParallel(Collection<T> elements, Predicate<? super T> predicate) {
        return elements.parallelStream().anyMatch(predicate);
    }

    public static <T> boolean containsValueParallel(Map<?, T> map, Predicate<? super T> predicate) {
        return Util.containsParallel(map.values(), predicate);
    }

    public static <T> void forEachOrdered(Collection<T> collection, Consumer<? super T> consumer) {
        collection.stream().forEachOrdered(consumer);
    }

    public static <T> void forEachValueOrdered(Map<?, T> map, Consumer<? super T> consumer) {
        Util.forEachOrdered(map.values(), consumer);
    }

    public static void forEachPlayerOnline(Consumer<? super Player> consumer) {
        Util.forEachOrdered(Bukkit.getOnlinePlayers(), consumer);
    }

    public static int clampValue(int min, int max, int value) {
        if (value < min) {
            return min;
        }
        if (value > max) {
            return max;
        }
        return value;
    }

    public static <C extends Collection<Material>> C getMaterialList(List<String> strings, Supplier<C> supplier) {
        Collection ret = (Collection)supplier.get();
        strings.forEach(string -> ret.add(Util.getMaterial(string)));
        return (C)ret;
    }

    public static <E extends Enum<E>> E enumValueSafe(Class<E> clazz, String name) {
        try {
            return Enum.valueOf(clazz, name);
        }
        catch (Exception e) {
            return null;
        }
    }

    public static double getMaxHealth(LivingEntity entity) {
        return entity.getAttribute(Attribute.GENERIC_MAX_HEALTH).getValue();
    }

    public static void setMaxHealth(LivingEntity entity, double maxHealth) {
        entity.getAttribute(Attribute.GENERIC_MAX_HEALTH).setBaseValue(maxHealth);
    }

    public static Vector makeFinite(Vector vector) {
        boolean negative;
        double x = vector.getX();
        double y = vector.getY();
        double z = vector.getZ();
        if (Double.isNaN(x)) {
            x = 0.0;
        }
        if (Double.isNaN(y)) {
            y = 0.0;
        }
        if (Double.isNaN(z)) {
            z = 0.0;
        }
        if (Double.isInfinite(x)) {
            negative = x < 0.0;
            double d = x = negative ? -1.0 : 1.0;
        }
        if (Double.isInfinite(y)) {
            negative = y < 0.0;
            double d = y = negative ? -1.0 : 1.0;
        }
        if (Double.isInfinite(z)) {
            negative = z < 0.0;
            z = negative ? -1.0 : 1.0;
        }
        return new Vector(x, y, z);
    }

    public static Location makeFinite(Location location) {
        boolean negative;
        double x = location.getX();
        double y = location.getY();
        double z = location.getZ();
        float yaw = location.getYaw();
        float pitch = location.getPitch();
        if (Float.isNaN(yaw)) {
            yaw = 0.0f;
        }
        if (Float.isNaN(pitch)) {
            pitch = 0.0f;
        }
        if (Float.isInfinite(yaw)) {
            negative = yaw < 0.0f;
            float f = yaw = negative ? -1.0f : 1.0f;
        }
        if (Float.isInfinite(pitch)) {
            negative = pitch < 0.0f;
            float f = pitch = negative ? -1.0f : 1.0f;
        }
        if (Double.isNaN(x)) {
            x = 0.0;
        }
        if (Double.isNaN(y)) {
            y = 0.0;
        }
        if (Double.isNaN(z)) {
            z = 0.0;
        }
        if (Double.isInfinite(x)) {
            negative = x < 0.0;
            double d = x = negative ? -1.0 : 1.0;
        }
        if (Double.isInfinite(y)) {
            negative = y < 0.0;
            double d = y = negative ? -1.0 : 1.0;
        }
        if (Double.isInfinite(z)) {
            negative = z < 0.0;
            z = negative ? -1.0 : 1.0;
        }
        return new Location(location.getWorld(), x, y, z, yaw, pitch);
    }

    public static Vector getVector(String str, Player caster) {
        String[] vecStrings = str.split(",");
        if (caster != null) {
            Expression xe = new Expression(MagicSpells.doSubjectVariableReplacements(caster, vecStrings[0]));
            BigDecimal result = xe.eval().setScale(3, RoundingMode.HALF_UP);
            double x = result.doubleValue();
            Expression ye = new Expression(MagicSpells.doSubjectVariableReplacements(caster, vecStrings[1]));
            result = ye.eval().setScale(3, RoundingMode.HALF_UP);
            double y = result.doubleValue();
            Expression ze = new Expression(MagicSpells.doSubjectVariableReplacements(caster, vecStrings[2]));
            result = ze.eval().setScale(3, RoundingMode.HALF_UP);
            double z = result.doubleValue();
            return new Vector(x, y, z);
        }
        return new Vector(Double.parseDouble(vecStrings[0]), Double.parseDouble(vecStrings[1]), Double.parseDouble(vecStrings[2]));
    }

    public static String colorize(String string) {
        return MagicSpells.getVolatileCodeHandler().colorize(string);
    }

    public static String decolorize(String string) {
        return ChatColor.stripColor((String)Util.colorize(string));
    }

    public static String doVarReplacementAndColorize(Player player, String string) {
        return Util.colorize(MagicSpells.doVariableReplacements(player, string));
    }

    public static EntityType getPigmanEntityType() {
        try {
            return EntityType.valueOf((String)"ZOMBIFIED_PIGLIN");
        }
        catch (IllegalArgumentException ex) {
            return EntityType.valueOf((String)"PIG_ZOMBIE");
        }
    }

    public static void setInventoryTitle(Player player, String title, int size) {
        title = Util.doVarReplacementAndColorize(player, title);
        MagicSpells.getVolatileCodeHandler().setInventoryTitle(player, title, size);
    }

    static {
        for (EntityType type : EntityType.values()) {
            if (type == null || type.getName() == null) continue;
            entityTypeMap.put(type.getName().toLowerCase(), type);
            entityTypeMap.put(type.name().toLowerCase(), type);
            entityTypeMap.put(type.name().toLowerCase().replace("_", ""), type);
        }
        entityTypeMap.put("zombiepig", Util.getPigmanEntityType());
        entityTypeMap.put("mooshroom", EntityType.MUSHROOM_COW);
        entityTypeMap.put("cat", EntityType.OCELOT);
        entityTypeMap.put("golem", EntityType.IRON_GOLEM);
        entityTypeMap.put("snowgolem", EntityType.SNOWMAN);
        entityTypeMap.put("dragon", EntityType.ENDER_DRAGON);
        HashMap<String, EntityType> toAdd = new HashMap<String, EntityType>();
        for (Map.Entry<String, EntityType> entry : entityTypeMap.entrySet()) {
            toAdd.put(entry.getKey() + 's', entry.getValue());
        }
        entityTypeMap.putAll(toAdd);
        entityTypeMap.put("endermen", EntityType.ENDERMAN);
        entityTypeMap.put("wolves", EntityType.WOLF);
        uniqueIds = new HashMap<String, String>();
    }
}

