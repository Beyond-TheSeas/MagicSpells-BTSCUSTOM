/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.List;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class MountSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private int duration = this.getConfigInt("duration", 0);
    private final boolean reverse = this.getConfigBoolean("reverse", false);

    public MountSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.duration < 0) {
            this.duration = 0;
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            LivingEntity target = targetInfo.getTarget();
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.mount(livingEntity, target, args2);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.mount(caster, target, null);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    private void mount(LivingEntity caster, LivingEntity target, String[] args2) {
        if (caster == null || target == null) {
            return;
        }
        if (this.reverse) {
            if (!caster.getPassengers().isEmpty()) {
                caster.eject();
            }
            if (caster.getVehicle() != null) {
                caster.getVehicle().eject();
            }
            if (target.getVehicle() != null) {
                target.getVehicle().eject();
            }
            caster.addPassenger((Entity)target);
            if (this.duration > 0) {
                LivingEntity finalTarget = target;
                MagicSpells.scheduleDelayedTask(() -> caster.removePassenger((Entity)finalTarget), this.duration);
            }
            this.sendMessages(caster, target, args2);
            return;
        }
        if (caster.getVehicle() != null) {
            Entity veh = caster.getVehicle();
            veh.eject();
            List passengers = caster.getPassengers();
            if (passengers.isEmpty()) {
                return;
            }
            caster.eject();
            for (Entity e : passengers) {
                veh.addPassenger(e);
                if (this.duration <= 0) continue;
                MagicSpells.scheduleDelayedTask(() -> veh.removePassenger(e), this.duration);
            }
            return;
        }
        for (Entity e : target.getPassengers()) {
            if (!(e instanceof LivingEntity)) continue;
            target = (LivingEntity)e;
            break;
        }
        caster.eject();
        target.addPassenger((Entity)caster);
        if (this.duration > 0) {
            LivingEntity finalTarget1 = target;
            MagicSpells.scheduleDelayedTask(() -> finalTarget1.removePassenger((Entity)caster), this.duration);
        }
        this.sendMessages(caster, target, args2);
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        Entity vehicle = player.getVehicle();
        List passengers = player.getPassengers();
        if (!passengers.isEmpty()) {
            player.eject();
        }
        if (vehicle instanceof Player) {
            vehicle.eject();
        }
    }

    @EventHandler
    public void onDeath(PlayerDeathEvent event) {
        Player player = event.getEntity();
        Entity vehicle = player.getVehicle();
        List passengers = player.getPassengers();
        if (!passengers.isEmpty()) {
            player.eject();
        }
        if (vehicle instanceof Player) {
            vehicle.eject();
        }
    }
}

