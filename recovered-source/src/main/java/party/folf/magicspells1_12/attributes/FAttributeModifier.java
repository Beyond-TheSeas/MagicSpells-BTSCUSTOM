/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.attribute.AttributeModifier$Operation
 *  org.bukkit.inventory.EquipmentSlot
 */
package party.folf.magicspells1_12.attributes;

import java.lang.reflect.InvocationTargetException;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlot;
import party.folf.magicspells1_12.attributes.FAttribute;
import party.folf.magicspells1_12.attributes.ReflectionUtils;

public class FAttributeModifier {
    private String name;
    private EquipmentSlot slot;
    private AttributeModifier.Operation operation;
    private double amount;
    private UUID uuid;

    public FAttributeModifier(UUID uuid, String name, double amount, AttributeModifier.Operation operation, EquipmentSlot slot) {
        this.name = name;
        this.slot = slot;
        this.operation = operation;
        this.amount = amount;
        this.uuid = uuid;
    }

    public FAttributeModifier(Object modifier) {
        try {
            this.name = (String)modifier.getClass().getMethod("getString", String.class).invoke(modifier, "Name");
            String slotName = modifier.getClass().getMethod("getString", String.class).invoke(modifier, "Slot").toString().toUpperCase();
            if (slotName.equalsIgnoreCase("offhand")) {
                slotName = "off_hand";
            } else if (slotName.equalsIgnoreCase("mainhand")) {
                slotName = "hand";
            }
            this.slot = EquipmentSlot.valueOf((String)slotName.toUpperCase());
            this.operation = AttributeModifier.Operation.values()[(Integer)modifier.getClass().getMethod("getInt", String.class).invoke(modifier, "Operation")];
            this.amount = (Double)modifier.getClass().getMethod("getDouble", String.class).invoke(modifier, "Amount");
            this.uuid = new UUID((Long)modifier.getClass().getMethod("getLong", String.class).invoke(modifier, "UUIDMost"), (Long)modifier.getClass().getMethod("getLong", String.class).invoke(modifier, "UUIDLeast"));
        }
        catch (IllegalAccessException | IllegalArgumentException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
            Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
            e.printStackTrace();
        }
    }

    public Object getNBT(FAttribute attribute) {
        try {
            Object data = ReflectionUtils.getNMSClass("NBTTagCompound").newInstance();
            if (data != null) {
                data.getClass().getMethod("setString", String.class, String.class).invoke(data, "AttributeName", attribute.getBukkitName());
                data.getClass().getMethod("setString", String.class, String.class).invoke(data, "Name", this.name);
                if (this.slot != null) {
                    data.getClass().getMethod("setString", String.class, String.class).invoke(data, "Slot", this.getSlotName(this.slot));
                }
                data.getClass().getMethod("setInt", String.class, Integer.TYPE).invoke(data, "Operation", this.operation.ordinal());
                data.getClass().getMethod("setDouble", String.class, Double.TYPE).invoke(data, "Amount", this.amount);
                data.getClass().getMethod("setLong", String.class, Long.TYPE).invoke(data, "UUIDMost", this.uuid.getMostSignificantBits());
                data.getClass().getMethod("setLong", String.class, Long.TYPE).invoke(data, "UUIDLeast", this.uuid.getLeastSignificantBits());
                return data;
            }
            Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible Server version! Missing classes.");
            return null;
        }
        catch (IllegalAccessException | IllegalArgumentException | InstantiationException | NoSuchMethodException | SecurityException | InvocationTargetException e) {
            Bukkit.getLogger().info("[ItemAttributeAPI] Incompatible server version! Some methods can't be applied.");
            e.printStackTrace();
            return null;
        }
    }

    public String getName() {
        return this.name;
    }

    public EquipmentSlot getSlot() {
        return this.slot;
    }

    public AttributeModifier.Operation getOperation() {
        return this.operation;
    }

    public double getAmount() {
        return this.amount;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    private String getSlotName(EquipmentSlot slot) {
        switch (slot) {
            case HAND: {
                return "mainhand";
            }
            case OFF_HAND: {
                return "offhand";
            }
        }
        return slot.name().toLowerCase();
    }
}

