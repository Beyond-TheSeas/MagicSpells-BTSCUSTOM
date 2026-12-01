/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Biome
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.Util;
import java.util.EnumSet;
import org.bukkit.Location;
import org.bukkit.block.Biome;
import org.bukkit.entity.LivingEntity;

public class BiomeCondition
extends Condition {
    private final EnumSet<Biome> biomes = EnumSet.noneOf(Biome.class);

    @Override
    public boolean initialize(String var) {
        String[] s;
        for (String value : s = var.split(",")) {
            Biome biome = Util.enumValueSafe(Biome.class, value.toUpperCase());
            if (biome == null) {
                DebugHandler.debugBadEnumValue(Biome.class, value.toUpperCase());
                continue;
            }
            this.biomes.add(biome);
        }
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(livingEntity, target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.biomes.contains(location.getBlock().getBiome());
    }
}

