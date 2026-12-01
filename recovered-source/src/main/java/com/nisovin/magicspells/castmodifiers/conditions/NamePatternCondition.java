/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.RegexUtil;
import java.util.regex.Pattern;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class NamePatternCondition
extends Condition {
    private String rawPattern;
    private Pattern compiledPattern;

    @Override
    public boolean initialize(String var) {
        if (var == null || var.isEmpty()) {
            return false;
        }
        this.rawPattern = var;
        this.compiledPattern = Pattern.compile(this.rawPattern);
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        if (!(target instanceof Player)) {
            return false;
        }
        return RegexUtil.matches(this.compiledPattern, target.getName()) || RegexUtil.matches(this.compiledPattern, ((Player)target).getDisplayName());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

