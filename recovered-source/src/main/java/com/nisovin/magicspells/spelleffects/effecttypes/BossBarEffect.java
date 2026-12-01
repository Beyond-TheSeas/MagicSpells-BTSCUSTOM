/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.boss.BarColor
 *  org.bukkit.boss.BarStyle
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spelleffects.effecttypes;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.managers.BossBarManager;
import com.nisovin.magicspells.variables.Variable;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;

public class BossBarEffect
extends SpellEffect {
    private String namespaceKey;
    private String title;
    private String color;
    private String style;
    private String strVar;
    private Variable variable;
    private String maxVar;
    private Variable maxVariable;
    private double maxValue;
    private BarColor barColor;
    private BarStyle barStyle;
    private int duration;
    private double progress;
    private boolean broadcast;

    @Override
    protected void loadFromConfig(ConfigurationSection config) {
        this.namespaceKey = config.getString("namespace-key");
        this.title = config.getString("title", "");
        this.color = config.getString("color", "red");
        this.style = config.getString("style", "solid");
        this.strVar = config.getString("variable", "");
        this.maxValue = config.getDouble("max-value", 100.0);
        this.maxVar = config.getString("variable-max", "");
        if (this.namespaceKey != null && !MagicSpells.getBossBarManager().isNameSpaceKey(this.namespaceKey)) {
            MagicSpells.error("Wrong namespace-key defined! '" + this.namespaceKey + "'");
        }
        try {
            this.barColor = BarColor.valueOf((String)this.color.toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            this.barColor = BarColor.WHITE;
            MagicSpells.error("Wrong bar color defined! '" + this.color + "'");
        }
        try {
            this.barStyle = BarStyle.valueOf((String)this.style.toUpperCase());
        }
        catch (IllegalArgumentException ignored) {
            this.barStyle = BarStyle.SOLID;
            MagicSpells.error("Wrong bar style defined! '" + this.style + "'");
        }
        this.duration = config.getInt("duration", 60);
        this.progress = config.getDouble("progress", 1.0);
        if (this.progress > 1.0) {
            this.progress = 1.0;
        }
        if (this.progress < 0.0) {
            this.progress = 0.0;
        }
        this.broadcast = config.getBoolean("broadcast", false);
    }

    @Override
    public void initializeModifiers() {
        super.initializeModifiers();
        this.variable = MagicSpells.getVariableManager().getVariable(this.strVar);
        if (this.variable == null && !this.strVar.isEmpty()) {
            MagicSpells.error("Wrong variable defined! '" + this.strVar + "'");
        }
        this.maxVariable = MagicSpells.getVariableManager().getVariable(this.maxVar);
        if (this.maxVariable == null && !this.maxVar.isEmpty()) {
            MagicSpells.error("Wrong variable defined! '" + this.maxVar + "'");
        }
    }

    @Override
    protected Runnable playEffectEntity(Entity entity) {
        if (this.barStyle == null || this.barColor == null) {
            return null;
        }
        if (this.broadcast) {
            Util.forEachPlayerOnline(this::createBar);
        } else if (entity instanceof Player) {
            this.createBar((Player)entity);
        }
        return null;
    }

    private void createBar(Player player) {
        BossBarManager.Bar bar = MagicSpells.getBossBarManager().getBar(player, this.namespaceKey);
        String newTitle = Util.doVarReplacementAndColorize(player, this.title);
        if (this.maxVariable == null) {
            if (this.variable == null) {
                bar.set(newTitle, this.progress, this.barStyle, this.barColor);
            } else {
                double diff = this.variable.getValue(player) / this.maxValue;
                if (diff > 0.0 && diff < 1.0) {
                    bar.set(newTitle, diff, this.barStyle, this.barColor);
                }
            }
        } else if (this.variable == null) {
            double diff = this.progress / this.maxVariable.getValue(player);
            if (diff > 0.0 && diff < 1.0) {
                bar.set(newTitle, diff, this.barStyle, this.barColor);
            }
        } else {
            double diff = this.variable.getValue(player) / this.maxVariable.getValue(player);
            if (this.maxVariable.getValue(player) <= this.variable.getValue(player)) {
                bar.set(newTitle, 1.0, this.barStyle, this.barColor);
            }
            if (this.maxVariable.getValue(player) > this.variable.getValue(player) && diff > 0.0 && diff < 1.0) {
                bar.set(newTitle, diff, this.barStyle, this.barColor);
            }
        }
        if (this.duration > 0) {
            MagicSpells.scheduleDelayedTask(bar::remove, this.duration);
        }
    }
}

