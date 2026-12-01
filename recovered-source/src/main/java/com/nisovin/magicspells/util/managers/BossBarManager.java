/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.NamespacedKey
 *  org.bukkit.boss.BarColor
 *  org.bukkit.boss.BarFlag
 *  org.bukkit.boss.BarStyle
 *  org.bukkit.boss.BossBar
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.util.managers;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.NamespacedKey;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public class BossBarManager {
    private final Pattern VALID_NAMESPACE_KEY = Pattern.compile("[a-z0-9._-]+");
    private final String NAMESPACE_KEY_DEFAULT = "ms_default";
    private final String NAMESPACE_KEY_VARIABLE = "ms_variable";
    private final Set<Bar> bars = new HashSet<Bar>();

    public String getNamespaceKeyVariable() {
        return "ms_variable";
    }

    public boolean isNameSpaceKey(String namespaceKey) {
        return this.VALID_NAMESPACE_KEY.matcher(namespaceKey).matches();
    }

    private NamespacedKey createNamespaceKey(String namespaceKey) {
        return new NamespacedKey((Plugin)MagicSpells.plugin, namespaceKey);
    }

    public Bar getBar(Player player, String namespaceKey) {
        if (namespaceKey == null || namespaceKey.isEmpty()) {
            namespaceKey = "ms_default";
        }
        Bar finalBar = null;
        for (Bar bar : this.bars) {
            if (!bar.player.equals(player) || !bar.namespaceKey.equals(namespaceKey)) continue;
            finalBar = bar;
            break;
        }
        if (finalBar == null) {
            BossBar bossBar = Bukkit.createBossBar((String)"", (BarColor)BarColor.WHITE, (BarStyle)BarStyle.SOLID, (BarFlag[])new BarFlag[0]);
            finalBar = new Bar(bossBar, player, namespaceKey);
            this.bars.add(finalBar);
        }
        return finalBar;
    }

    public void turnOff() {
        this.bars.forEach(Bar::deleteBossbar);
        this.bars.clear();
    }

    public class Bar {
        final BossBar bossbar;
        final Player player;
        final String namespaceKey;

        public Bar(BossBar bossbar, Player player, String namespaceKey) {
            this.bossbar = bossbar;
            this.player = player;
            this.namespaceKey = namespaceKey;
        }

        public void set(String title, double progress, BarStyle style, BarColor color) {
            this.bossbar.setTitle(Util.colorize(title));
            this.bossbar.setStyle(style);
            this.bossbar.setColor(color);
            this.bossbar.setProgress(progress);
            this.bossbar.addPlayer(this.player);
        }

        public void addFlag(BarFlag flag) {
            this.bossbar.addFlag(flag);
        }

        public void deleteBossbar() {
            this.bossbar.removeAll();
        }

        public void remove() {
            this.deleteBossbar();
            BossBarManager.this.bars.remove(this);
        }
    }
}

