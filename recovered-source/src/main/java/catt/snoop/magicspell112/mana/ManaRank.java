/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 */
package catt.snoop.magicspell112.mana;

import org.bukkit.ChatColor;

public class ManaRank {
    private String name;
    private String prefix;
    private char symbol;
    private int barSize;
    private int maxMana;
    private int startingMana;
    private int regenAmount;
    private boolean regenWithPercent;
    private int regenInterval;
    private ChatColor colorFull;
    private ChatColor colorEmpty;

    ManaRank() {
    }

    ManaRank(String name, String prefix, char symbol, int barSize, int maxMana, int startingMana, int regenAmount, boolean regenWithPercent, int regenInterval, ChatColor colorFull, ChatColor colorEmpty) {
        this.name = name;
        this.prefix = prefix;
        this.symbol = symbol;
        this.barSize = barSize;
        this.maxMana = maxMana;
        this.startingMana = startingMana;
        this.regenAmount = regenAmount;
        this.regenWithPercent = regenWithPercent;
        this.regenInterval = regenInterval;
        this.colorFull = colorFull;
        this.colorEmpty = colorEmpty;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public void setPrefix(String prefix) {
        this.prefix = prefix;
    }

    public char getSymbol() {
        return this.symbol;
    }

    public void setSymbol(char symbol) {
        this.symbol = symbol;
    }

    public int getBarSize() {
        return this.barSize;
    }

    public void setBarSize(int barSize) {
        this.barSize = barSize;
    }

    public int getMaxMana() {
        return this.maxMana;
    }

    public void setMaxMana(int maxMana) {
        this.maxMana = maxMana;
    }

    public int getStartingMana() {
        return this.startingMana;
    }

    public void setStartingMana(int startingMana) {
        this.startingMana = startingMana;
    }

    public int getRegenAmount() {
        return this.regenAmount;
    }

    public void setRegenAmount(int regenAmount) {
        this.regenAmount = regenAmount;
    }

    public boolean isRegenWithPercent() {
        return this.regenWithPercent;
    }

    public void setRegenWithPercent(boolean regenWithPercent) {
        this.regenWithPercent = regenWithPercent;
    }

    public int getRegenInterval() {
        return this.regenInterval;
    }

    public void setRegenInterval(int regenInterval) {
        this.regenInterval = regenInterval;
    }

    public ChatColor getColorFull() {
        return this.colorFull;
    }

    public void setColorFull(ChatColor colorFull) {
        this.colorFull = colorFull;
    }

    public ChatColor getColorEmpty() {
        return this.colorEmpty;
    }

    public void setColorEmpty(ChatColor colorEmpty) {
        this.colorEmpty = colorEmpty;
    }

    public String toString() {
        return "ManaRank:[name=" + this.name + ",prefix=" + this.prefix + ",symbol=" + this.symbol + ",barSize" + this.barSize + ",maxMana=" + this.maxMana + ",startingMana=" + this.startingMana + ",regenAmount=" + this.regenAmount + ",regenInterval=" + this.regenInterval + ",colorFull=" + this.colorFull + ",colorEmpty=" + this.colorEmpty + ']';
    }
}

