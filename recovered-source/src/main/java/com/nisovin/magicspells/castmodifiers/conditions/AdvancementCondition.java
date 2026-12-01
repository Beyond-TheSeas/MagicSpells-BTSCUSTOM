/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.NamespacedKey
 *  org.bukkit.advancement.Advancement
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.Condition;
import java.util.HashSet;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.advancement.Advancement;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class AdvancementCondition
extends Condition {
    private Set<Advancement> advancements;

    @Override
    public boolean initialize(String var) {
        String[] adv;
        if (var == null || var.isEmpty()) {
            return false;
        }
        this.advancements = new HashSet<Advancement>();
        for (String str : adv = var.split(",")) {
            NamespacedKey key;
            Advancement advancement;
            String[] keys2 = str.split(":");
            if (keys2.length >= 2) {
                if (!keys2[0].equalsIgnoreCase("minecraft") || (advancement = Bukkit.getAdvancement((NamespacedKey)(key = NamespacedKey.minecraft((String)keys2[1].toLowerCase())))) == null) continue;
                this.advancements.add(advancement);
                continue;
            }
            if (keys2.length < 1 || (advancement = Bukkit.getAdvancement((NamespacedKey)(key = new NamespacedKey((Plugin)MagicSpells.getInstance(), keys2[0])))) == null) continue;
            this.advancements.add(advancement);
        }
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.hasAdvancement(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.hasAdvancement(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean hasAdvancement(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        Player player = (Player)livingEntity;
        for (Advancement advancement : this.advancements) {
            if (player.getAdvancementProgress(advancement).isDone()) continue;
            return false;
        }
        return true;
    }
}

