/*
 * Decompiled with CFR.
 */
package party.folf.magicspells1_12.attributes;

public enum FAttribute {
    GENERIC_MAX_HEALTH("generic.maxHealth"),
    GENERIC_FOLLOW_RANGE("generic.followRange"),
    GENERIC_KNOCKBACK_RESISTANCE("generic.knockbackResistance"),
    GENERIC_MOVEMENT_SPEED("generic.movementSpeed"),
    GENERIC_ATTACK_DAMAGE("generic.attackDamage"),
    GENERIC_ARMOR("generic.armor"),
    GENERIC_ARMOR_TOUGHNESS("generic.armorToughness"),
    GENERIC_ATTACK_SPEED("generic.attackSpeed"),
    GENERIC_LUCK("generic.luck"),
    HORSE_JUMP_STRENGTH("horse.jumpStrength"),
    ZOMBIE_SPAWN_REINFORCEMENTS("zombie.spawnReinforcements"),
    GENERIC_FLYING_SPEED("generic.flyingSpeed");

    private final String bukkitName;

    private FAttribute(String name) {
        this.bukkitName = name;
    }

    public static FAttribute fromName(String name) {
        for (FAttribute value : FAttribute.values()) {
            if (!value.getBukkitName().equals(name)) continue;
            return value;
        }
        return null;
    }

    public String getBukkitName() {
        return this.bukkitName;
    }
}

