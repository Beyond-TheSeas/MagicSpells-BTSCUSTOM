/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.boss.BarColor
 *  org.bukkit.boss.BarStyle
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 *  org.bukkit.scoreboard.Objective
 */
package com.nisovin.magicspells.variables;

import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Objective;

public abstract class Variable {
    protected double defaultValue = 0.0;
    protected String defaultStringValue = "0.0";
    protected double minValue = 0.0;
    protected double maxValue = Double.MAX_VALUE;
    protected boolean expBar;
    protected boolean permanent;
    protected Objective objective;
    protected String bossBarTitle;
    protected BarStyle bossBarStyle;
    protected BarColor bossBarColor;
    protected String bossBarNamespacedKey;

    public final void init(double defaultValue, double minValue, double maxValue, boolean permanent, Objective objective, boolean expBar, String bossBarTitle, BarStyle bossBarStyle, BarColor bossBarColor, String bossBarNamespacedKey) {
        this.defaultValue = defaultValue;
        this.defaultStringValue = defaultValue + "";
        this.minValue = minValue;
        this.maxValue = maxValue;
        this.permanent = permanent;
        this.objective = objective;
        this.expBar = expBar;
        this.bossBarTitle = bossBarTitle;
        this.bossBarStyle = bossBarStyle;
        this.bossBarColor = bossBarColor;
        this.bossBarNamespacedKey = bossBarNamespacedKey;
        this.init();
    }

    protected void init() {
    }

    public final void set(Player player, double amount) {
        this.set(player.getName(), amount);
    }

    public void parseAndSet(Player player, String textValue) {
        this.parseAndSet(player.getName(), textValue);
    }

    public abstract void set(String var1, double var2);

    public void parseAndSet(String player, String textValue) {
        this.set(player, Double.parseDouble(textValue));
    }

    public double getValue(Player player) {
        if (player == null) {
            return this.getValue("");
        }
        return this.getValue(player.getName());
    }

    public abstract double getValue(String var1);

    public final void reset(Player player) {
        this.reset(player.getName());
    }

    public abstract void reset(String var1);

    public void loadExtraData(ConfigurationSection section) {
    }

    public String getStringValue(Player player) {
        return this.getStringValue(player.getName());
    }

    public String getStringValue(String player) {
        return this.getValue(player) + "";
    }

    public double getMaxValue() {
        return this.maxValue;
    }

    public double getDefaultValue() {
        return this.defaultValue;
    }

    public String getDefaultStringValue() {
        return this.defaultStringValue;
    }

    public boolean isPermanent() {
        return this.permanent;
    }

    public boolean isDisplayedOnExpBar() {
        return !this.expBar;
    }

    public String getBossBarTitle() {
        return this.bossBarTitle;
    }

    public BarStyle getBossBarStyle() {
        return this.bossBarStyle;
    }

    public BarColor getBossBarColor() {
        return this.bossBarColor;
    }

    public String getBossBarNamespacedKey() {
        return this.bossBarNamespacedKey;
    }
}

