/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.GameMode
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.world.ChunkLoadEvent
 *  org.bukkit.permissions.Permissible
 */
package com.nisovin.magicspells.listeners;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Perm;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.ParticleProjectileHitEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import org.bukkit.GameMode;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.world.ChunkLoadEvent;
import org.bukkit.permissions.Permissible;

public class MagicSpellListener
implements Listener {
    private final NoMagicZoneManager noMagicZoneManager = MagicSpells.getNoMagicZoneManager();

    public MagicSpellListener(MagicSpells plugin) {
    }

    @EventHandler
    public void onSpellTarget(SpellTargetEvent event) {
        LivingEntity target = event.getTarget();
        Spell spell = event.getSpell();
        if (target == null) {
            return;
        }
        if (Perm.NOTARGET.has((Permissible)target)) {
            event.setCancelled(true);
        }
        if (target instanceof Player && ((Player)target).getGameMode() == GameMode.SPECTATOR) {
            event.setCancelled(true);
        }
        if (spell != null && this.noMagicZoneManager != null && this.noMagicZoneManager.willFizzle(target, spell)) {
            event.setCancelled(true);
        }
        if (this.isMSEntity((Entity)target)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onProjectileHit(ParticleProjectileHitEvent event) {
        LivingEntity target = event.getTarget();
        if (target == null) {
            return;
        }
        if (this.isMSEntity((Entity)target)) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onChunkLoad(ChunkLoadEvent event) {
        for (Entity entity : event.getChunk().getEntities()) {
            if (!this.isMSEntity(entity)) continue;
            entity.remove();
        }
    }

    @EventHandler
    public void onEntityDamage(EntityDamageEvent event) {
        Entity entity = event.getEntity();
        if (entity == null) {
            return;
        }
        if (!this.isMSEntity(entity)) {
            return;
        }
        event.setCancelled(true);
    }

    private boolean isMSEntity(Entity entity) {
        return entity.getScoreboardTags().contains("MS_ARMOR_STAND") || entity.getScoreboardTags().contains("MS_ENTITY");
    }

    private boolean isATEntity(Entity entity) {
        return entity.getScoreboardTags().contains("MS_ARMOR_STAND") || entity.getScoreboardTags().contains("MS_ENTITY");
    }
}

