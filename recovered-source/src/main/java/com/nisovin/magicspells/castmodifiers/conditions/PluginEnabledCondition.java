/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.util.compat.CompatBasics;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class PluginEnabledCondition
extends Condition {
    private String pluginName = null;

    @Override
    public boolean initialize(String var) {
        if (var == null) {
            return false;
        }
        if ((var = var.trim()).isEmpty()) {
            return false;
        }
        this.pluginName = var;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check();
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check();
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.check();
    }

    private boolean check() {
        if (this.pluginName == null) {
            return false;
        }
        return CompatBasics.pluginEnabled(this.pluginName);
    }
}

