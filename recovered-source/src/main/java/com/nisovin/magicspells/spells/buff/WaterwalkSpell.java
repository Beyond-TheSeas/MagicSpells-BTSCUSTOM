/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.GameMode
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.block.BlockFace
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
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
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class WaterwalkSpell
extends BuffSpell {
    private final Set<UUID> waterwalking;
    private final float speed = this.getConfigFloat("speed", 0.05f);
    private Ticker ticker;

    public WaterwalkSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.waterwalking = new HashSet<UUID>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        if (!(entity instanceof Player)) {
            return true;
        }
        this.waterwalking.add(entity.getUniqueId());
        this.startTicker();
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.waterwalking.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.waterwalking.remove(entity.getUniqueId());
        ((Player)entity).setFlying(false);
        if (((Player)entity).getGameMode() != GameMode.CREATIVE) {
            ((Player)entity).setAllowFlight(false);
        }
        if (this.waterwalking.isEmpty()) {
            this.stopTicker();
        }
    }

    @Override
    protected void turnOff() {
        for (UUID id : this.waterwalking) {
            Player pl = Bukkit.getPlayer((UUID)id);
            if (pl == null || !pl.isValid()) continue;
            pl.setFlying(false);
            if (pl.getGameMode() == GameMode.CREATIVE) continue;
            pl.setAllowFlight(false);
        }
        this.waterwalking.clear();
        this.stopTicker();
    }

    private void startTicker() {
        if (this.ticker != null) {
            return;
        }
        this.ticker = new Ticker();
    }

    private void stopTicker() {
        if (this.ticker == null) {
            return;
        }
        this.ticker.stop();
        this.ticker = null;
    }

    private class Ticker
    implements Runnable {
        private final int taskId = MagicSpells.scheduleRepeatingTask(this, 5, 5);
        private int count = 0;

        private Ticker() {
        }

        @Override
        public void run() {
            ++this.count;
            if (this.count >= 4) {
                this.count = 0;
            }
            for (UUID id : WaterwalkSpell.this.waterwalking) {
                Player pl = Bukkit.getPlayer((UUID)id);
                if (pl == null || !pl.isValid() || !pl.isOnline()) continue;
                Location loc = pl.getLocation();
                Block feet = loc.getBlock();
                Block underfeet = feet.getRelative(BlockFace.DOWN);
                if (feet.getType() == Material.STATIONARY_WATER) {
                    loc.setY(Math.floor(loc.getY() + 1.0) + 0.1);
                    pl.teleport(loc);
                } else if (pl.isFlying() && BlockUtils.isAir(underfeet.getType())) {
                    loc.setY(Math.floor(loc.getY() - 1.0) + 0.1);
                    pl.teleport(loc);
                }
                feet = pl.getLocation().getBlock();
                underfeet = feet.getRelative(BlockFace.DOWN);
                if (BlockUtils.isAir(feet.getType()) && (underfeet.getType() == Material.WATER || underfeet.getType() == Material.STATIONARY_WATER)) {
                    if (!pl.isFlying()) {
                        pl.setAllowFlight(true);
                        pl.setFlying(true);
                        pl.setFlySpeed(WaterwalkSpell.this.speed);
                    }
                    if (this.count != 0) continue;
                    WaterwalkSpell.this.addUseAndChargeCost((LivingEntity)pl);
                    continue;
                }
                if (!pl.isFlying()) continue;
                pl.setFlying(false);
                if (pl.getGameMode() != GameMode.CREATIVE) {
                    pl.setAllowFlight(false);
                }
                pl.setFlySpeed(0.1f);
            }
        }

        public void stop() {
            MagicSpells.cancelTask(this.taskId);
        }
    }
}

