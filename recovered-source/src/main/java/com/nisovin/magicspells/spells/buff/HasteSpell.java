/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.player.PlayerToggleSneakEvent
 *  org.bukkit.event.player.PlayerToggleSprintEvent
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package com.nisovin.magicspells.spells.buff;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Bukkit;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerToggleSneakEvent;
import org.bukkit.event.player.PlayerToggleSprintEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class HasteSpell
extends BuffSpell {
    private final Map<UUID, HasteData> hasted;
    private final int strength = this.getConfigInt("effect-strength", 3);
    private final int boostDuration = this.getConfigInt("boost-duration", 300);
    private final int accelerationDelay = this.getConfigInt("acceleration-delay", 0);
    private final int accelerationAmount = this.getConfigInt("acceleration-amount", 0);
    private final int accelerationIncrease = this.getConfigInt("acceleration-increase", 0);
    private final int accelerationInterval = this.getConfigInt("acceleration-interval", 0);
    private final boolean hidden = this.getConfigBoolean("hidden", false);
    private boolean acceleration;

    public HasteSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.accelerationDelay >= 0 && this.accelerationAmount > 0 && this.accelerationIncrease > 0 && this.accelerationInterval > 0) {
            this.acceleration = true;
        }
        this.hasted = new HashMap<UUID, HasteData>();
    }

    @Override
    public boolean castBuff(LivingEntity entity, float power, String[] args2) {
        this.hasted.put(entity.getUniqueId(), new HasteData(FastMath.round((float)this.strength * power)));
        return true;
    }

    @Override
    public boolean isActive(LivingEntity entity) {
        return this.hasted.containsKey(entity.getUniqueId());
    }

    @Override
    public void turnOffBuff(LivingEntity entity) {
        HasteData data = this.hasted.get(entity.getUniqueId());
        if (data == null) {
            return;
        }
        MagicSpells.cancelTask(data.task);
        this.hasted.remove(entity.getUniqueId());
        entity.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 1, 0));
        entity.removePotionEffect(PotionEffectType.SPEED);
    }

    @Override
    protected void turnOff() {
        for (UUID id : this.hasted.keySet()) {
            Entity e = Bukkit.getEntity((UUID)id);
            if (!(e instanceof LivingEntity)) continue;
            LivingEntity livingEntity = (LivingEntity)e;
            livingEntity.removePotionEffect(PotionEffectType.SPEED);
            HasteData data = this.hasted.get(id);
            if (data == null) continue;
            MagicSpells.cancelTask(data.task);
        }
        this.hasted.clear();
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onPlayerToggleSprint(PlayerToggleSprintEvent event) {
        Player pl = event.getPlayer();
        if (!this.isActive((LivingEntity)pl)) {
            return;
        }
        if (this.isExpired((LivingEntity)pl)) {
            this.turnOff((LivingEntity)pl);
            return;
        }
        HasteData data = this.hasted.get(pl.getUniqueId());
        int amplifier = data.strength;
        if (event.isSprinting()) {
            event.setCancelled(true);
            this.addUseAndChargeCost((LivingEntity)pl);
            this.playSpellEffects(EffectPosition.CASTER, (Entity)pl);
            pl.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, this.boostDuration, amplifier, false, !this.hidden));
            if (this.acceleration) {
                data.task = MagicSpells.scheduleRepeatingTask(() -> {
                    if (data.count >= this.accelerationAmount) {
                        MagicSpells.cancelTask(data.task);
                        return;
                    }
                    data.count++;
                    pl.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, this.boostDuration, amplifier + data.count * this.accelerationIncrease, false, !this.hidden));
                }, this.accelerationDelay, this.accelerationInterval);
            }
        } else {
            pl.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 1, 0, false, !this.hidden));
            pl.removePotionEffect(PotionEffectType.SPEED);
            this.playSpellEffects(EffectPosition.DISABLED, (Entity)pl);
            MagicSpells.cancelTask(data.task);
            data.count = 0;
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onPlayerToggleSneak(PlayerToggleSneakEvent event) {
        Player pl = event.getPlayer();
        if (!this.isActive((LivingEntity)pl)) {
            return;
        }
        if (!pl.isSprinting()) {
            return;
        }
        pl.removePotionEffect(PotionEffectType.SPEED);
        HasteData data = this.hasted.get(pl.getUniqueId());
        if (data == null) {
            return;
        }
        MagicSpells.cancelTask(data.task);
    }

    private static class HasteData {
        private int task;
        private int count;
        private final int strength;

        private HasteData(int strength) {
            this.strength = strength;
        }
    }
}

