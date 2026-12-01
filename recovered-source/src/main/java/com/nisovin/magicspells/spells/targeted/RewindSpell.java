/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.spells.targeted;

import catt.snoop.magicspell112.mana.ManaChangeReason;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.TargetInfo;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerQuitEvent;

public class RewindSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final Map<LivingEntity, Rewinder> entities;
    private final int tickInterval = this.getConfigInt("tick-interval", 4);
    private int startDuration = this.getConfigInt("start-duration", 200);
    private final int rewindInterval = this.getConfigInt("rewind-interval", 2);
    private final int specialEffectInterval = this.getConfigInt("special-effect-interval", 5);
    private final int delayedEffectInterval = this.getConfigInt("delayed-effect-interval", 5);
    private final boolean rewindMana = this.getConfigBoolean("rewind-mana", false);
    private final boolean rewindHealth = this.getConfigBoolean("rewind-health", true);
    private final boolean allowForceRewind = this.getConfigBoolean("allow-force-rewind", true);
    private Subspell rewindSpell;
    private final String rewindSpellName = this.getConfigString("spell-on-rewind", "");

    public RewindSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.startDuration /= this.tickInterval;
        this.entities = new ConcurrentHashMap<LivingEntity, Rewinder>();
    }

    @Override
    public void initialize() {
        super.initialize();
        this.rewindSpell = new Subspell(this.rewindSpellName);
        if (!this.rewindSpell.process()) {
            if (!this.rewindSpellName.isEmpty()) {
                MagicSpells.error("RewindSpell '" + this.internalName + "' has an invalid spell-on-rewind defined!");
            }
            this.rewindSpell = null;
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            if (this.targetSelf) {
                new Rewinder(livingEntity, livingEntity, power);
            } else {
                TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
                if (targetInfo == null) {
                    return this.noTarget(livingEntity);
                }
                this.sendMessages(livingEntity, targetInfo.getTarget(), args2);
                new Rewinder(livingEntity, targetInfo.getTarget(), power);
            }
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity player, LivingEntity livingEntity, float v) {
        new Rewinder(player, livingEntity, v);
        this.sendMessages(player, livingEntity, null);
        this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)livingEntity);
        this.playSpellEffectsTrail(player.getLocation(), livingEntity.getLocation());
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity livingEntity, float v) {
        new Rewinder(null, livingEntity, v);
        this.playSpellEffects(EffectPosition.TARGET, (Entity)livingEntity);
        return true;
    }

    @EventHandler(ignoreCancelled=true)
    public void onSpellCast(SpellCastEvent e) {
        if (!this.allowForceRewind) {
            return;
        }
        LivingEntity caster = e.getCaster();
        if (!this.entities.containsKey(caster)) {
            return;
        }
        if (!e.getSpell().getInternalName().equals(this.internalName)) {
            return;
        }
        this.entities.get(caster).rewind();
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent e) {
        Player pl = e.getPlayer();
        if (!this.entities.containsKey(pl)) {
            return;
        }
        this.entities.get(pl).stop();
    }

    private class ForceRewinder
    implements Runnable {
        private final int taskId;
        private int counter;
        private final int startMana;
        private final double startHealth;
        private final LivingEntity entity;
        private Location tempLocation;
        private List<Location> locations;

        private ForceRewinder(LivingEntity entity, List<Location> locations, double startHealth, int startMana) {
            this.locations = locations;
            this.entity = entity;
            this.startMana = startMana;
            this.startHealth = startHealth;
            this.counter = locations.size();
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, RewindSpell.this.rewindInterval);
        }

        @Override
        public void run() {
            if (this.entity == null || !this.entity.isValid() || this.entity.isDead()) {
                this.cancel();
                return;
            }
            if (this.locations != null && this.locations.size() > 0) {
                this.tempLocation = this.locations.get(this.counter - 1);
            }
            if (this.tempLocation != null) {
                this.entity.teleport(this.tempLocation);
                this.locations.remove(this.tempLocation);
                if (RewindSpell.this.delayedEffectInterval > 0 && this.counter % RewindSpell.this.delayedEffectInterval == 0) {
                    this.locations.forEach(loc -> RewindSpell.this.playSpellEffects(EffectPosition.DELAYED, loc));
                }
            }
            --this.counter;
            if (this.counter <= 0) {
                this.stop();
            }
        }

        private void stop() {
            MagicSpells.cancelTask(this.taskId);
            if (RewindSpell.this.rewindHealth) {
                this.entity.setHealth(this.startHealth);
            }
            if (this.entity instanceof Player && RewindSpell.this.rewindMana) {
                MagicSpells.getManaHandler().setMana((Player)this.entity, this.startMana, ManaChangeReason.OTHER);
            }
        }

        private void cancel() {
            MagicSpells.cancelTask(this.taskId);
            this.locations.clear();
            this.locations = null;
        }
    }

    private class Rewinder
    implements Runnable {
        private final int taskId;
        private int counter = 0;
        private int startMana;
        private final double startHealth;
        private final LivingEntity caster;
        private final float power;
        private final LivingEntity entity;
        private final List<Location> locations = new ArrayList<Location>();

        private Rewinder(LivingEntity caster, LivingEntity entity, float power) {
            this.caster = caster;
            this.power = power;
            this.entity = entity;
            if (entity instanceof Player) {
                this.startMana = MagicSpells.getManaHandler().getMana((Player)entity);
            }
            this.startHealth = entity.getHealth();
            RewindSpell.this.entities.put(entity, this);
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, RewindSpell.this.tickInterval);
        }

        @Override
        public void run() {
            this.locations.add(this.entity.getLocation());
            if (RewindSpell.this.specialEffectInterval > 0 && this.counter % RewindSpell.this.specialEffectInterval == 0) {
                this.locations.forEach(loc -> RewindSpell.this.playSpellEffects(EffectPosition.SPECIAL, loc));
            }
            ++this.counter;
            if (this.counter >= RewindSpell.this.startDuration) {
                this.rewind();
            }
        }

        private void rewind() {
            MagicSpells.cancelTask(this.taskId);
            RewindSpell.this.entities.remove(this.entity);
            if (RewindSpell.this.rewindSpell != null) {
                RewindSpell.this.rewindSpell.cast(this.caster, this.power);
            }
            new ForceRewinder(this.entity, this.locations, this.startHealth, this.startMana);
        }

        private void stop() {
            MagicSpells.cancelTask(this.taskId);
            RewindSpell.this.entities.remove(this.entity);
        }
    }
}

