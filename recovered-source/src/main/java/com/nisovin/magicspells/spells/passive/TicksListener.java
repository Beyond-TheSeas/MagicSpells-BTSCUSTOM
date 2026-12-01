/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.World
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntitySpawnEvent
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 *  org.bukkit.event.world.ChunkLoadEvent
 *  org.bukkit.event.world.ChunkUnloadEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellForgetEvent;
import com.nisovin.magicspells.events.SpellLearnEvent;
import com.nisovin.magicspells.spells.PassiveSpell;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.ArrayList;
import java.util.Collection;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

public class TicksListener
extends PassiveListener {
    private Ticker ticker;

    @Override
    public void initialize(String var) {
        if (var == null || var.isEmpty()) {
            return;
        }
        try {
            int interval = Integer.parseInt(var);
            this.ticker = new Ticker(this.passiveSpell, interval);
        }
        catch (NumberFormatException numberFormatException) {
            // empty catch block
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (!player.isValid() || !this.hasSpell((LivingEntity)player) || !this.canTrigger((LivingEntity)player)) continue;
            this.ticker.add((LivingEntity)player);
        }
        for (World world : Bukkit.getWorlds()) {
            for (LivingEntity livingEntity : world.getLivingEntities()) {
                if (!this.canTrigger(livingEntity)) continue;
                this.ticker.add(livingEntity);
            }
        }
    }

    @Override
    public void turnOff() {
        this.ticker.turnOff();
    }

    @EventHandler
    @OverridePriority
    public void onChunkLoad(ChunkLoadEvent event) {
        for (Entity entity : event.getChunk().getEntities()) {
            if (!(entity instanceof LivingEntity) || !this.canTrigger((LivingEntity)entity)) continue;
            this.ticker.add((LivingEntity)entity);
        }
    }

    @EventHandler
    @OverridePriority
    public void onChunkUnload(ChunkUnloadEvent event) {
        for (Entity entity : event.getChunk().getEntities()) {
            if (!(entity instanceof LivingEntity) || !this.canTrigger((LivingEntity)entity)) continue;
            this.ticker.remove((LivingEntity)entity);
        }
    }

    @EventHandler
    @OverridePriority
    public void onEntitySpawn(EntitySpawnEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof Player) {
            return;
        }
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        if (!this.canTrigger((LivingEntity)entity)) {
            return;
        }
        this.ticker.add((LivingEntity)entity);
    }

    @EventHandler
    @OverridePriority
    public void onJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (!this.canTrigger((LivingEntity)player)) {
            return;
        }
        this.ticker.add((LivingEntity)player);
    }

    @EventHandler
    @OverridePriority
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        if (!this.canTrigger((LivingEntity)player)) {
            return;
        }
        this.ticker.remove((LivingEntity)player);
    }

    @EventHandler
    @OverridePriority
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        if (!this.canTrigger((LivingEntity)player)) {
            return;
        }
        this.ticker.remove((LivingEntity)player);
    }

    @EventHandler
    @OverridePriority
    public void onRespawn(PlayerRespawnEvent event) {
        Player player = event.getPlayer();
        if (!this.hasSpell((LivingEntity)player)) {
            return;
        }
        if (!this.canTrigger((LivingEntity)player)) {
            return;
        }
        this.ticker.add((LivingEntity)player);
    }

    @EventHandler
    @OverridePriority
    public void onLearn(SpellLearnEvent event) {
        Spell spell = event.getSpell();
        if (!(spell instanceof PassiveSpell)) {
            return;
        }
        if (!spell.getInternalName().equals(this.passiveSpell.getInternalName())) {
            return;
        }
        this.ticker.add((LivingEntity)event.getLearner());
    }

    @EventHandler
    @OverridePriority
    public void onForget(SpellForgetEvent event) {
        Spell spell = event.getSpell();
        if (!(spell instanceof PassiveSpell)) {
            return;
        }
        if (!spell.getInternalName().equals(this.passiveSpell.getInternalName())) {
            return;
        }
        this.ticker.remove((LivingEntity)event.getForgetter());
    }

    private static class Ticker
    implements Runnable {
        private final Collection<LivingEntity> entities;
        private final PassiveSpell passiveSpell;
        private final int taskId;
        private final String profilingKey;

        public Ticker(PassiveSpell passiveSpell, int interval) {
            this.passiveSpell = passiveSpell;
            this.taskId = MagicSpells.scheduleRepeatingTask(this, interval, interval);
            this.profilingKey = MagicSpells.profilingEnabled() ? "PassiveTick:" + interval : null;
            this.entities = new ArrayList<LivingEntity>();
        }

        public void add(LivingEntity livingEntity) {
            this.entities.add(livingEntity);
        }

        public void remove(LivingEntity livingEntity) {
            this.entities.remove(livingEntity);
        }

        @Override
        public void run() {
            long start = System.nanoTime();
            for (LivingEntity entity : new ArrayList<LivingEntity>(this.entities)) {
                if (entity == null || !entity.isValid()) {
                    this.entities.remove(entity);
                    continue;
                }
                this.passiveSpell.activate(entity);
            }
            if (this.profilingKey != null) {
                MagicSpells.addProfile(this.profilingKey, System.nanoTime() - start);
            }
        }

        public void turnOff() {
            MagicSpells.cancelTask(this.taskId);
        }
    }
}

