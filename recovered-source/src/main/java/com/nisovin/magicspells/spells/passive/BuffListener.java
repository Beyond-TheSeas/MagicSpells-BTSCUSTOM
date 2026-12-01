/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.GameMode
 *  org.bukkit.World
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.EntitySpawnEvent
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerGameModeChangeEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 *  org.bukkit.event.world.ChunkLoadEvent
 *  org.bukkit.event.world.ChunkUnloadEvent
 */
package com.nisovin.magicspells.spells.passive;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellForgetEvent;
import com.nisovin.magicspells.events.SpellLearnEvent;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.spells.PassiveSpell;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.OverridePriority;
import java.util.EnumSet;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntitySpawnEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.event.world.ChunkUnloadEvent;

public class BuffListener
extends PassiveListener {
    private final EnumSet<GameMode> gameModes = EnumSet.of(GameMode.CREATIVE, GameMode.SPECTATOR);

    @Override
    public void initialize(String var) {
        for (Subspell s : this.passiveSpell.getActivatedSpells()) {
            if (!(s.getSpell() instanceof BuffSpell)) continue;
            BuffSpell buff = (BuffSpell)s.getSpell();
            buff.setAsEverlasting();
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.on((LivingEntity)player);
        }
        for (World world : Bukkit.getWorlds()) {
            for (LivingEntity livingEntity : world.getLivingEntities()) {
                if (!this.canTrigger(livingEntity)) continue;
                this.on(livingEntity);
            }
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
        this.on((LivingEntity)entity);
    }

    @EventHandler
    @OverridePriority
    public void onChunkLoad(ChunkLoadEvent event) {
        for (Entity entity : event.getChunk().getEntities()) {
            if (!(entity instanceof LivingEntity)) continue;
            this.on((LivingEntity)entity);
        }
    }

    @EventHandler
    @OverridePriority
    public void onChunkUnload(ChunkUnloadEvent event) {
        for (Entity entity : event.getChunk().getEntities()) {
            if (!(entity instanceof LivingEntity)) continue;
            this.off((LivingEntity)entity);
        }
    }

    @EventHandler
    @OverridePriority
    public void onGameModeChange(PlayerGameModeChangeEvent event) {
        if (this.gameModes.contains(event.getNewGameMode())) {
            this.off((LivingEntity)event.getPlayer());
        } else {
            this.on((LivingEntity)event.getPlayer());
        }
    }

    @EventHandler
    @OverridePriority
    public void onPlayerJoin(PlayerJoinEvent event) {
        this.on((LivingEntity)event.getPlayer());
    }

    @EventHandler
    @OverridePriority
    public void onPlayerQuit(PlayerQuitEvent event) {
        this.off((LivingEntity)event.getPlayer());
    }

    @EventHandler
    @OverridePriority
    public void onPlayerDeath(PlayerDeathEvent event) {
        this.off((LivingEntity)event.getEntity());
    }

    @EventHandler
    @OverridePriority
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        MagicSpells.scheduleDelayedTask(() -> this.on((LivingEntity)event.getPlayer()), 1);
    }

    @EventHandler
    @OverridePriority
    public void onSpellLearn(SpellLearnEvent event) {
        Spell spell = event.getSpell();
        if (!(spell instanceof PassiveSpell)) {
            return;
        }
        if (!spell.getInternalName().equalsIgnoreCase(this.passiveSpell.getInternalName())) {
            return;
        }
        MagicSpells.scheduleDelayedTask(() -> this.on((LivingEntity)event.getLearner()), 1);
    }

    @EventHandler
    @OverridePriority
    public void onSpellForget(SpellForgetEvent event) {
        Spell spell = event.getSpell();
        if (!(spell instanceof PassiveSpell)) {
            return;
        }
        if (!spell.getInternalName().equalsIgnoreCase(this.passiveSpell.getInternalName())) {
            return;
        }
        this.off((LivingEntity)event.getForgetter());
    }

    private void on(LivingEntity entity) {
        if (!this.canTrigger(entity, true)) {
            return;
        }
        if (!this.hasSpell(entity)) {
            return;
        }
        for (Subspell s : this.passiveSpell.getActivatedSpells()) {
            BuffSpell buff;
            if (!(s.getSpell() instanceof BuffSpell) || (buff = (BuffSpell)s.getSpell()).isActive(entity)) continue;
            buff.castAtEntity(entity, entity, 1.0f);
        }
    }

    private void off(LivingEntity entity) {
        if (!this.canTrigger(entity, true)) {
            return;
        }
        if (!this.hasSpell(entity)) {
            return;
        }
        for (Subspell s : this.passiveSpell.getActivatedSpells()) {
            BuffSpell buff;
            if (!(s.getSpell() instanceof BuffSpell) || !(buff = (BuffSpell)s.getSpell()).isActive(entity)) continue;
            buff.turnOff(entity);
        }
    }
}

