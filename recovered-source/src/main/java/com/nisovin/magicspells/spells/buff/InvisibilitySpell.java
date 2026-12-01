/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Creature
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.entity.EntityPickupItemEvent
 *  org.bukkit.event.entity.EntityTargetEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Creature;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityTargetEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.Plugin;

public class InvisibilitySpell
extends BuffSpell {
    private final Set<UUID> invisibles;
    private double mobRadius = this.getConfigDouble("mob-radius", 30.0);
    private final boolean preventPickups = this.getConfigBoolean("prevent-pickups", true);

    public InvisibilitySpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.mobRadius > (double)MagicSpells.getGlobalRadius()) {
            this.mobRadius = MagicSpells.getGlobalRadius();
        }
        this.invisibles = new HashSet<UUID>();
    }

    @Override
    public void initialize() {
        super.initialize();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        if (!(entity instanceof Player)) {
            return false;
        }
        this.makeInvisible(entity);
        this.invisibles.add(entity.getUniqueId());
        return true;
    }

    @Override
    public boolean recastBuff(LivingEntity entity, float power, String[] args2) {
        if (!(entity instanceof Player)) {
            return false;
        }
        this.makeInvisible(entity);
        if (this.invisibles.contains(entity.getUniqueId())) {
            this.invisibles.add(entity.getUniqueId());
        }
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.invisibles.contains(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        this.invisibles.remove(entity.getUniqueId());
        if (entity instanceof Player) {
            Util.forEachPlayerOnline(p -> p.showPlayer((Plugin)MagicSpells.getInstance(), (Player)entity));
        }
    }

    @Override
    protected void turnOff() {
        this.invisibles.clear();
    }

    private void makeInvisible(LivingEntity entity) {
        Util.forEachPlayerOnline(p -> p.hidePlayer((Plugin)MagicSpells.getInstance(), (Player)entity));
        for (Entity e : entity.getNearbyEntities(this.mobRadius, this.mobRadius, this.mobRadius)) {
            Creature creature;
            LivingEntity target;
            if (!(e instanceof Creature) || (target = (creature = (Creature)e).getTarget()) == null || !target.equals(entity)) continue;
            creature.setTarget(null);
        }
    }

    @EventHandler
    public void onEntityItemPickup(EntityPickupItemEvent event) {
        if (!this.preventPickups) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!this.isActive(entity)) {
            return;
        }
        event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled=true)
    public void onEntityTarget(EntityTargetEvent event) {
        Entity target = event.getTarget();
        if (!(target instanceof LivingEntity)) {
            return;
        }
        if (!this.isActive((LivingEntity)target)) {
            return;
        }
        event.setCancelled(true);
    }

    @EventHandler(priority=EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        for (UUID id : this.invisibles) {
            Entity entity = Bukkit.getEntity((UUID)id);
            if (entity == null || !(entity instanceof Player)) continue;
            player.hidePlayer((Plugin)MagicSpells.getInstance(), (Player)entity);
        }
        if (this.isActive((LivingEntity)player)) {
            Util.forEachPlayerOnline(p -> p.hidePlayer((Plugin)MagicSpells.getInstance(), player));
        }
    }
}

