/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.potion.PotionType
 */
package com.nisovin.magicspells.handlers;

import com.nisovin.magicspells.handlers.DebugHandler;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.potion.PotionType;

public enum PotionEffectHandler {
    SPEED("speed"),
    SLOW("slowness"),
    FAST_DIGGING("haste"),
    SLOW_DIGGING("mining_fatigue"),
    INCREASE_DAMAGE("strength"),
    HEAL("instant_health"),
    HARM("instant_damage"),
    JUMP("jump_boost"),
    CONFUSION("nausea"),
    REGENERATION("regeneration"),
    DAMAGE_RESISTANCE("resistance"),
    FIRE_RESISTANCE("fire_resistance"),
    WATER_BREATHING("water_breathing"),
    INVISIBILITY("invisibility"),
    BLINDNESS("blindness"),
    NIGHT_VISION("night_vision"),
    HUNGER("hunger"),
    WEAKNESS("weakness"),
    POISON("poison"),
    WITHER("wither"),
    HEALTH_BOOST("health_boost"),
    ABSORPTION("absorption"),
    SATURATION("saturation"),
    GLOWING("glowing"),
    LEVITATION("levitation"),
    LUCK("luck"),
    UNLUCK("unluck"),
    SLOW_FALLING("slow_falling"),
    CONDUIT_POWER("conduit_power"),
    DOLPHINS_GRACE("dolphins_grace"),
    BAD_OMEN("bad_omen"),
    HERO_OF_THE_VILLAGE("hero_of_the_village");

    private final String[] names;
    private static Map<String, PotionEffectType> namesToType;
    private static boolean initialized;

    private PotionEffectHandler(String ... names) {
        this.names = names;
    }

    private static void initialize() {
        if (initialized) {
            return;
        }
        namesToType = new HashMap<String, PotionEffectType>();
        for (PotionEffectHandler pe : PotionEffectHandler.values()) {
            PotionEffectType type = PotionEffectType.getByName((String)pe.name());
            if (type == null) continue;
            namesToType.put(pe.name().toLowerCase(), type);
            for (String s : pe.names) {
                namesToType.put(s.toLowerCase(), type);
            }
        }
        initialized = true;
    }

    public static PotionEffectType getPotionEffectType(String identification) {
        PotionEffectHandler.initialize();
        PotionEffectType potion = namesToType.get(identification.toLowerCase());
        if (potion != null) {
            return potion;
        }
        return PotionEffectType.getByName((String)identification);
    }

    public static PotionType getPotionType(String name) {
        try {
            return PotionType.valueOf((String)name.toUpperCase());
        }
        catch (IllegalArgumentException e) {
            DebugHandler.debugIllegalArgumentException(e);
            return null;
        }
    }

    static {
        namesToType = null;
        initialized = false;
    }
}

