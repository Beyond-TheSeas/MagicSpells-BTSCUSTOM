/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.GameMode
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerToggleSneakEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.util.Vector;

public class WindwalkSpell
extends BuffSpell {
    private final Set<UUID> flyers;
    private final int maxY = this.getConfigInt("max-y", 260);
    private final int maxAltitude = this.getConfigInt("max-altitude", 100);
    private final float flySpeed = this.getConfigFloat("fly-speed", 0.1f);
    private final float launchSpeed = this.getConfigFloat("launch-speed", 1.0f);
    private final boolean cancelOnLand = this.getConfigBoolean("cancel-on-land", true);
    private HeightMonitor heightMonitor;

    public WindwalkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.flyers = new HashSet<UUID>();
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.cancelOnLand) {
            this.registerEvents(new SneakListener());
        }
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        if (!(entity instanceof Player)) {
            return true;
        }
        if (this.launchSpeed > 0.0f) {
            entity.teleport(entity.getLocation().add(0.0, 0.25, 0.0));
            entity.setVelocity(new Vector(0.0f, this.launchSpeed, 0.0f));
        }
        this.flyers.add(entity.getUniqueId());
        ((Player)entity).setAllowFlight(true);
        ((Player)entity).setFlying(true);
        ((Player)entity).setFlySpeed(this.flySpeed);
        if (this.heightMonitor == null && (this.maxY > 0 || this.maxAltitude > 0)) {
            this.heightMonitor = new HeightMonitor();
        }
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.flyers.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.flyers.remove(entity.getUniqueId());
        ((Player)entity).setFlying(false);
        if (((Player)entity).getGameMode() != GameMode.CREATIVE) {
            ((Player)entity).setAllowFlight(false);
        }
        ((Player)entity).setFlySpeed(0.1f);
        entity.setFallDistance(0.0f);
        if (this.heightMonitor != null && this.flyers.isEmpty()) {
            this.heightMonitor.stop();
            this.heightMonitor = null;
        }
    }

    @Override
    protected void turnOff() {
        for (UUID id : this.flyers) {
            Player player = Bukkit.getPlayer((UUID)id);
            if (player == null || !player.isValid()) continue;
            this.turnOff((LivingEntity)player);
        }
        this.flyers.clear();
        if (this.heightMonitor == null) {
            return;
        }
        this.heightMonitor.stop();
        this.heightMonitor = null;
    }

    private class HeightMonitor
    implements Runnable {
        private final int taskId = MagicSpells.scheduleRepeatingTask(this, 20, 20);

        private HeightMonitor() {
        }

        @Override
        public void run() {
            for (UUID id : WindwalkSpell.this.flyers) {
                int ydiff;
                Player pl = Bukkit.getPlayer((UUID)id);
                if (pl == null || !pl.isValid()) continue;
                WindwalkSpell.this.addUseAndChargeCost((LivingEntity)pl);
                if (WindwalkSpell.this.maxY > 0 && (ydiff = pl.getLocation().getBlockY() - WindwalkSpell.this.maxY) > 0) {
                    pl.setVelocity(pl.getVelocity().setY((double)(-ydiff) * 1.5));
                    continue;
                }
                if (WindwalkSpell.this.maxAltitude <= 0 || (ydiff = pl.getLocation().getBlockY() - pl.getWorld().getHighestBlockYAt(pl.getLocation()) - WindwalkSpell.this.maxAltitude) <= 0) continue;
                pl.setVelocity(pl.getVelocity().setY((double)(-ydiff) * 1.5));
            }
        }

        public void stop() {
            MagicSpells.cancelTask(this.taskId);
        }
    }

    public class SneakListener
    implements Listener {
        @EventHandler(priority=EventPriority.MONITOR)
        public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
            Player player = event.getPlayer();
            if (!WindwalkSpell.this.isActive((LivingEntity)player)) {
                return;
            }
            if (BlockUtils.isAir(player.getLocation().subtract(0.0, 1.0, 0.0).getBlock().getType())) {
                return;
            }
            WindwalkSpell.this.turnOff((LivingEntity)player);
        }
    }
}

