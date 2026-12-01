/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.attribute.AttributeModifier$Operation
 */
package com.nisovin.magicspells.util;

import java.util.HashMap;
import java.util.Map;
import org.bukkit.attribute.AttributeModifier;
import party.folf.magicspells1_12.attributes.FAttribute;

public class AttributeUtil {

    public static enum AttributeType {
        GENERIC_ARMOR("generic.armor", "armor"),
        GENERIC_ARMOR_TOUGHNESS("generic.armortoughness", "armortoughness", "armor_toughness"),
        GENERIC_ATTACK_DAMAGE("generic.attackdamage", "attackdamage", "attack_damage"),
        GENERIC_ATTACK_SPEED("generic.attackspeed", "attackspeed", "attack_speed"),
        GENERIC_FLYING_SPEED("generic.flyingspeed", "flyingspeed", "flying_speed"),
        GENERIC_FOLLOW_RANGE("generic.followrange", "followrange", "follow_range"),
        GENERIC_KNOCKBACK_RESISTANCE("generic.knockbackresistance", "knockbackresistance", "knockback_resistance"),
        GENERIC_LUCK("generic.luck", "luck"),
        GENERIC_MAX_HEALTH("generic.maxhealth", "maxhealth", "max_health"),
        GENERIC_MOVEMENT_SPEED("generic.movementspeed", "movementspeed", "movement_speed"),
        HORSE_JUMP_STRENGTH("horsejumpstrength", "horse_jump_strength"),
        ZOMBIE_SPAWN_REINFORCEMENTS("zombiespawnreinforcements", "zombie_spawn_reinforcements");

        private final String[] names;
        private static final Map<String, FAttribute> nameMap;

        private AttributeType(String ... names) {
            this.names = names;
        }

        public static FAttribute getAttribute(String attribute) {
            return nameMap.get(attribute.toLowerCase());
        }

        static {
            nameMap = new HashMap<String, FAttribute>();
            for (AttributeType type : AttributeType.values()) {
                FAttribute attribute = FAttribute.valueOf(type.name());
                nameMap.put(type.name().toLowerCase(), attribute);
                for (String s : type.names) {
                    nameMap.put(s.toLowerCase(), attribute);
                }
            }
        }
    }

    public static enum AttributeOperation {
        ADD_NUMBER("add_number", "addnumber"),
        ADD_SCALAR("add_scalar", "addscalar"),
        MULTIPLY_SCALAR_1("multiply_scalar", "multiplyscalar");

        private final String[] names;
        private static final Map<String, AttributeModifier.Operation> nameMap;

        private AttributeOperation(String ... names) {
            this.names = names;
        }

        public AttributeModifier.Operation toBukkitOperation() {
            return nameMap.get(this.names[0]);
        }

        public static AttributeModifier.Operation getOperation(String operation) {
            return nameMap.get(operation.toLowerCase());
        }

        static {
            nameMap = new HashMap<String, AttributeModifier.Operation>();
            for (AttributeOperation op : AttributeOperation.values()) {
                AttributeModifier.Operation operation = AttributeModifier.Operation.valueOf((String)op.name());
                nameMap.put(op.name().toLowerCase(), operation);
                for (String s : op.names) {
                    nameMap.put(s.toLowerCase(), operation);
                }
            }
        }
    }
}

