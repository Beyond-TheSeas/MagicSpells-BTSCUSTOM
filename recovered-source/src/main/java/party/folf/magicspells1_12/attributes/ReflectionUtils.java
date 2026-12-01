/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 */
package party.folf.magicspells1_12.attributes;

import java.util.HashMap;
import org.bukkit.Bukkit;

public class ReflectionUtils {
    private static final String version = Bukkit.getServer().getClass().getName().split("\\.")[3];
    private static final String nmsPackage = "net.minecraft.server." + version + ".";
    private static final String cbcPackage = "org.bukkit.craftbukkit." + version + ".";
    private static final HashMap<String, Class<?>> nmsCache = new HashMap();

    public static Class<?> getNMSClass(String name) {
        try {
            if (!nmsCache.containsKey(name)) {
                nmsCache.put(name, Class.forName(nmsPackage + name));
            }
            return nmsCache.get(name);
        }
        catch (ClassNotFoundException e) {
            Bukkit.getLogger().info("[Reflection] Can't find NMS Class! (" + nmsPackage + name + ")");
            return null;
        }
    }

    public static Class<?> getCBClass(String name) {
        try {
            return Class.forName(cbcPackage + name);
        }
        catch (ClassNotFoundException e) {
            Bukkit.getLogger().info("[Reflection] Can't find CB Class! (" + cbcPackage + name + ")");
            return null;
        }
    }
}

