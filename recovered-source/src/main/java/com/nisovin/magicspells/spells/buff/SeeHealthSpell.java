/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  net.md_5.bungee.api.ChatMessageType
 *  net.md_5.bungee.api.chat.BaseComponent
 *  net.md_5.bungee.api.chat.TextComponent
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class SeeHealthSpell
extends BuffSpell {
    private final Set<UUID> bars;
    private final String colors = "01234567890abcdef";
    private final Random random = new Random();
    private final int barSize = this.getConfigInt("bar-size", 20);
    private final int interval = this.getConfigInt("update-interval", 5);
    private final String symbol = this.getConfigString("symbol", "=");
    private Updater updater;

    public SeeHealthSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.bars = new HashSet<UUID>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        if (!(entity instanceof Player)) {
            return true;
        }
        this.bars.add(entity.getUniqueId());
        this.updater = new Updater();
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.bars.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.bars.remove(entity.getUniqueId());
        if (this.updater != null && this.bars.isEmpty()) {
            this.updater.stop();
            this.updater = null;
        }
    }

    @Override
    protected void turnOff() {
        for (UUID id : this.bars) {
            Player player = Bukkit.getPlayer((UUID)id);
            if (player == null || !player.isValid()) continue;
            player.updateInventory();
        }
        this.bars.clear();
        if (this.updater != null) {
            this.updater.stop();
            this.updater = null;
        }
    }

    private ChatColor getRandomColor() {
        return ChatColor.getByChar((char)"01234567890abcdef".charAt(this.random.nextInt("01234567890abcdef".length())));
    }

    private void showHealthBar(Player player, LivingEntity entity) {
        int i;
        double pct = entity.getHealth() / Util.getMaxHealth(entity);
        ChatColor color = ChatColor.GREEN;
        if (pct <= 0.2) {
            color = ChatColor.DARK_RED;
        } else if (pct <= 0.4) {
            color = ChatColor.RED;
        } else if (pct <= 0.6) {
            color = ChatColor.GOLD;
        } else if (pct <= 0.8) {
            color = ChatColor.YELLOW;
        }
        StringBuilder sb = new StringBuilder(this.barSize);
        sb.append(this.getRandomColor().toString());
        int remain = (int)Math.round((double)this.barSize * pct);
        sb.append(color);
        for (i = 0; i < remain; ++i) {
            sb.append(this.symbol);
        }
        if (remain < this.barSize) {
            sb.append(ChatColor.DARK_GRAY);
            for (i = 0; i < this.barSize - remain; ++i) {
                sb.append(this.symbol);
            }
        }
        player.spigot().sendMessage(ChatMessageType.ACTION_BAR, (BaseComponent)new TextComponent(sb.toString()));
    }

    private class Updater
    implements Runnable {
        private final int taskId;

        private Updater() {
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, SeeHealthSpell.this.interval);
        }

        @Override
        public void run() {
            for (UUID id : SeeHealthSpell.this.bars) {
                TargetInfo target;
                Player player = Bukkit.getPlayer((UUID)id);
                if (player == null || !player.isValid() || (target = SeeHealthSpell.this.getTargetedEntity((LivingEntity)player, 1.0f)) == null) continue;
                SeeHealthSpell.this.showHealthBar(player, (LivingEntity)target.getTarget());
            }
        }

        public void stop() {
            MagicSpells.cancelTask(this.taskId);
        }
    }
}

