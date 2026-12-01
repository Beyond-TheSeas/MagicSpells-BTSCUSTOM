/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.HashMultimap
 *  com.google.common.collect.Multimap
 *  org.bukkit.Bukkit
 *  org.bukkit.inventory.ItemStack
 */
package party.folf.magicspells1_12.attributes;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.lang.reflect.InvocationTargetException;
import org.bukkit.Bukkit;
import org.bukkit.inventory.ItemStack;
import party.folf.magicspells1_12.attributes.FAttribute;
import party.folf.magicspells1_12.attributes.FAttributeModifier;
import party.folf.magicspells1_12.attributes.ReflectionUtils;

public class ItemAttributes {
    private Object modifiers;

    public ItemAttributes() {
        try {
            this.modifiers = ReflectionUtils.getNMSClass("NBTTagList").newInstance();
            if (this.modifiers == null) {
                Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible Server version! Missing classes.");
            }
        }
        catch (IllegalAccessException | InstantiationException e) {
            Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
            e.printStackTrace();
        }
    }

    public void addModifier(FAttribute attribute, FAttributeModifier modifier) {
        if (this.modifiers != null) {
            try {
                this.modifiers.getClass().getMethod("add", ReflectionUtils.getNMSClass("NBTBase")).invoke(this.modifiers, modifier.getNBT(attribute));
            }
            catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
                e.printStackTrace();
            }
        }
    }

    public void removeModifier(int i) {
        if (this.modifiers != null) {
            try {
                try {
                    this.modifiers.getClass().getMethod("a", Integer.TYPE).invoke(this.modifiers, i);
                }
                catch (NoSuchMethodException e) {
                    this.modifiers.getClass().getMethod("remove", Integer.TYPE).invoke(this.modifiers, i);
                }
            }
            catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
                e.printStackTrace();
            }
        }
    }

    public void removeModifier(FAttribute attribute, FAttributeModifier modifier) {
        if (this.modifiers != null) {
            try {
                int size = (Integer)this.modifiers.getClass().getMethod("size", new Class[0]).invoke(this.modifiers, new Object[0]);
                for (int i = 0; i < size; ++i) {
                    if (!this.modifiers.getClass().getMethod("get", Integer.TYPE).invoke(this.modifiers, i).equals(modifier.getNBT(attribute))) continue;
                    try {
                        this.modifiers.getClass().getMethod("a", Integer.TYPE).invoke(this.modifiers, i);
                        continue;
                    }
                    catch (NoSuchMethodException e) {
                        this.modifiers.getClass().getMethod("remove", Integer.TYPE).invoke(this.modifiers, i);
                    }
                }
            }
            catch (IllegalAccessException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
                e.printStackTrace();
            }
        }
    }

    public Multimap<FAttribute, FAttributeModifier> getModifiers() {
        if (this.modifiers != null) {
            try {
                HashMultimap modifiers = HashMultimap.create();
                int size = (Integer)this.modifiers.getClass().getMethod("size", new Class[0]).invoke(this.modifiers, new Object[0]);
                for (int i = 0; i < size; ++i) {
                    Object modifier = this.modifiers.getClass().getMethod("get", Integer.TYPE).invoke(this.modifiers, i);
                    FAttribute attribute = FAttribute.fromName((String)modifier.getClass().getMethod("getString", String.class).invoke(modifier, "AttributeName"));
                    modifiers.put((Object)attribute, (Object)new FAttributeModifier(modifier));
                }
                return modifiers;
            }
            catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
                Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
                e.printStackTrace();
                return null;
            }
        }
        return null;
    }

    public ItemStack apply(ItemStack item) {
        try {
            Object itemNMS = ReflectionUtils.getCBClass("inventory.CraftItemStack").getMethod("asNMSCopy", ItemStack.class).invoke(null, item);
            itemNMS.getClass().getMethod("a", String.class, ReflectionUtils.getNMSClass("NBTBase")).invoke(itemNMS, "AttributeModifiers", this.modifiers);
            return (ItemStack)ReflectionUtils.getCBClass("inventory.CraftItemStack").getMethod("asBukkitCopy", ReflectionUtils.getNMSClass("ItemStack")).invoke(null, itemNMS);
        }
        catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
            Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
            e.printStackTrace();
            return null;
        }
    }

    public void getFromStack(ItemStack item) {
        try {
            Object itemNMS = ReflectionUtils.getCBClass("inventory.CraftItemStack").getMethod("asNMSCopy", ItemStack.class).invoke(null, item);
            Object itemNMSTag = itemNMS.getClass().getMethod("getTag", new Class[0]).invoke(itemNMS, new Object[0]);
            if (itemNMSTag != null) {
                this.modifiers = itemNMSTag.getClass().getMethod("getList", String.class, Integer.TYPE).invoke(itemNMSTag, "AttributeModifiers", 10);
            }
            if (this.modifiers == null) {
                this.modifiers = ReflectionUtils.getNMSClass("NBTTagList").newInstance();
            }
        }
        catch (IllegalAccessException | IllegalArgumentException | InstantiationException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
            Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
            e.printStackTrace();
        }
    }
}

