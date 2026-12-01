/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class StunSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final Map<UUID, StunnedInfo> stunnedLivingEntities;
    private final int interval = this.getConfigInt("interval", 5);
    private final int duration = (int)((long)(this.getConfigInt("duration", 200) / 20) * 1000L);
    private final boolean stunMonitor = this.getConfigBoolean("stun-monitor", true);
    private final boolean stunBody = this.getConfigBoolean("stun-body", true);
    private final boolean useTargetLocation = this.getConfigBoolean("use-target-location", true);
    private final Listener listener = new StunListener();

    public StunSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.stunnedLivingEntities = new HashMap<UUID, StunnedInfo>();
    }

    @Override
    public void initialize() {
        super.initialize();
        if (!this.stunBody && !this.stunMonitor) {
            MagicSpells.error("StunSpell '" + this.internalName + "' is not attempting to stun the body or the monitor.");
            return;
        }
        this.registerEvents(this.listener);
        MagicSpells.scheduleRepeatingTask(new StunMonitor(), this.interval, this.interval);
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(caster, power);
            if (targetInfo == null) {
                return this.noTarget(caster);
            }
            LivingEntity target = targetInfo.getTarget();
            power = targetInfo.getPower();
            this.stunLivingEntity(caster, target, Math.round((float)this.duration * power));
            this.sendMessages(caster, target, args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        if (!this.validTargetList.canTarget(caster, (Entity)target)) {
            return false;
        }
        this.stunLivingEntity(caster, target, Math.round((float)this.duration * power));
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        if (!this.validTargetList.canTarget((Entity)target)) {
            return false;
        }
        this.stunLivingEntity(null, target, Math.round((float)this.duration * power));
        return true;
    }

    private void stunLivingEntity(LivingEntity caster, LivingEntity target, int duration) {
        StunnedInfo info = new StunnedInfo(caster, target, System.currentTimeMillis() + (long)duration, target.getLocation());
        this.stunnedLivingEntities.put(target.getUniqueId(), info);
        if (caster != null) {
            this.playSpellEffects((Entity)caster, (Entity)target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        }
        this.playSpellEffectsBuff((Entity)target, entity -> {
            if (!(entity instanceof LivingEntity)) {
                return false;
            }
            return this.isStunned((LivingEntity)entity);
        });
    }

    public boolean isStunned(LivingEntity entity) {
        return this.stunnedLivingEntities.containsKey(entity.getUniqueId());
    }

    public void removeStun(LivingEntity entity) {
        this.stunnedLivingEntities.remove(entity.getUniqueId());
    }

    private class StunMonitor
    implements Runnable {
        private final Set<LivingEntity> toRemove = new HashSet<LivingEntity>();

        private StunMonitor() {
        }

        @Override
        public void run() {
            for (UUID id : StunSpell.this.stunnedLivingEntities.keySet()) {
                StunnedInfo info = (StunnedInfo)StunSpell.this.stunnedLivingEntities.get(id);
                LivingEntity entity = info.target;
                Long until = info.until;
                if (entity instanceof Player) continue;
                if (entity.isValid() && until > System.currentTimeMillis()) {
                    entity.teleport(info.targetLocation);
                    continue;
                }
                this.toRemove.add(entity);
            }
            for (LivingEntity entity : this.toRemove) {
                StunSpell.this.removeStun(entity);
            }
            this.toRemove.clear();
        }
    }

    private class StunListener
    implements Listener {
        private StunListener() {
        }

        @EventHandler
        private void onMove(PlayerMoveEvent event) {
            boolean movedMonitor;
            Player player = event.getPlayer();
            if (!StunSpell.this.isStunned((LivingEntity)player)) {
                return;
            }
            StunnedInfo info = (StunnedInfo)StunSpell.this.stunnedLivingEntities.get(player.getUniqueId());
            if (info == null) {
                return;
            }
            boolean shouldStun = false;
            Location from = event.getFrom();
            Location to = event.getTo();
            boolean movedBody = from.getX() != to.getX() || from.getY() != to.getY() || from.getZ() != to.getZ();
            boolean bl = movedMonitor = from.getPitch() != to.getPitch() || from.getYaw() != to.getYaw();
            if (StunSpell.this.stunBody && movedBody) {
                shouldStun = true;
            }
            if (StunSpell.this.stunMonitor && movedMonitor) {
                shouldStun = true;
            }
            if (!shouldStun) {
                return;
            }
            if (info.until > System.currentTimeMillis()) {
                event.setTo(StunSpell.this.useTargetLocation ? info.targetLocation : from);
                return;
            }
            StunSpell.this.removeStun((LivingEntity)player);
        }

        @EventHandler
        private void onInteract(PlayerInteractEvent event) {
            if (!StunSpell.this.isStunned((LivingEntity)event.getPlayer())) {
                return;
            }
            event.setCancelled(true);
        }

        @EventHandler
        private void onQuit(PlayerQuitEvent event) {
            Player player = event.getPlayer();
            if (!StunSpell.this.isStunned((LivingEntity)player)) {
                return;
            }
            StunSpell.this.removeStun((LivingEntity)player);
        }

        @EventHandler
        private void onDeath(PlayerDeathEvent event) {
            Player player = event.getEntity();
            if (!StunSpell.this.isStunned((LivingEntity)player)) {
                return;
            }
            StunSpell.this.removeStun((LivingEntity)player);
        }
    }

    private static class StunnedInfo {
        private final Long until;
        private final LivingEntity caster;
        private final LivingEntity target;
        private final Location targetLocation;

        private StunnedInfo(LivingEntity caster, LivingEntity target, Long until, Location targetLocation) {
            this.caster = caster;
            this.target = target;
            this.until = until;
            this.targetLocation = targetLocation;
        }
    }
}

