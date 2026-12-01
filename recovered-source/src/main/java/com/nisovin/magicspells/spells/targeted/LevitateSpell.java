/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerItemHeldEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.Util;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.util.Vector;

public class LevitateSpell
extends TargetedSpell
implements TargetedEntitySpell {
    private final Map<UUID, Levitator> levitating;
    private final int tickRate = this.getConfigInt("tick-rate", 5);
    private int duration = this.getConfigInt("duration", 10);
    private final float yOffset;
    private final float minDistance;
    private final float distanceChange;
    private float maxDistanceSquared;
    private final boolean cancelOnSpellCast;
    private final boolean cancelOnItemSwitch;
    private final boolean cancelOnTakeDamage;
    private final SpellFilter filter;

    public LevitateSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.duration < this.tickRate) {
            this.duration = this.tickRate;
        }
        this.yOffset = this.getConfigFloat("y-offset", 0.0f);
        this.minDistance = this.getConfigFloat("min-distance", 1.0f);
        this.distanceChange = this.getConfigFloat("distance-change", 0.0f);
        this.maxDistanceSquared = this.getConfigFloat("max-distance", 200.0f);
        this.cancelOnSpellCast = this.getConfigBoolean("cancel-on-spell-cast", false);
        this.cancelOnItemSwitch = this.getConfigBoolean("cancel-on-item-switch", true);
        this.cancelOnTakeDamage = this.getConfigBoolean("cancel-on-take-damage", true);
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> tagList = this.getConfigStringList("spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
        this.maxDistanceSquared *= this.maxDistanceSquared;
        this.levitating = new HashMap<UUID, Levitator>();
    }

    @Override
    public void initialize() {
        super.initialize();
        if (this.cancelOnItemSwitch) {
            this.registerEvents(new ItemSwitchListener());
        }
        if (this.cancelOnSpellCast) {
            this.registerEvents(new SpellCastListener());
        }
        if (this.cancelOnTakeDamage) {
            this.registerEvents(new DamageListener());
        }
    }

    @Override
    public void turnOff() {
        Util.forEachValueOrdered(this.levitating, rec$ -> ((Levitator)rec$).stop());
        this.levitating.clear();
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (this.isLevitating(livingEntity)) {
            this.levitating.remove(livingEntity.getUniqueId()).stop();
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        if (state == Spell.SpellCastState.NORMAL) {
            TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power);
            if (target == null) {
                return this.noTarget(livingEntity);
            }
            this.levitate(livingEntity, (Entity)target.getTarget());
            this.sendMessages(livingEntity, target.getTarget(), args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        this.levitate(caster, (Entity)target);
        return true;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    public boolean isBeingLevitated(LivingEntity entity) {
        for (Levitator levitator : this.levitating.values()) {
            if (!levitator.target.equals(entity)) continue;
            return true;
        }
        return false;
    }

    public void removeLevitate(LivingEntity entity) {
        ArrayList<LivingEntity> toRemove = new ArrayList<LivingEntity>();
        for (Levitator levitator : this.levitating.values()) {
            if (!levitator.target.equals(entity)) continue;
            toRemove.add(levitator.caster);
            levitator.stop();
        }
        for (LivingEntity caster : toRemove) {
            this.levitating.remove(caster.getUniqueId());
        }
        toRemove.clear();
    }

    private boolean isLevitating(LivingEntity entity) {
        return this.levitating.containsKey(entity.getUniqueId());
    }

    private void levitate(LivingEntity caster, Entity target) {
        double distance = caster.getLocation().distance(target.getLocation());
        Levitator lev = new Levitator(caster, target, this.duration / this.tickRate, distance);
        this.levitating.put(caster.getUniqueId(), lev);
        this.playSpellEffects((Entity)caster, target);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent event) {
        Player pl = event.getEntity();
        if (!this.isLevitating((LivingEntity)pl)) {
            return;
        }
        this.levitating.remove(pl.getUniqueId()).stop();
    }

    private class Levitator
    implements Runnable {
        private final LivingEntity caster;
        private final Entity target;
        private double distance;
        private final int duration;
        private int counter;
        private final int taskId;
        private boolean stopped;

        private Levitator(LivingEntity caster, Entity target, int duration, double distance) {
            this.caster = caster;
            this.target = target;
            this.duration = duration;
            this.distance = distance;
            this.counter = 0;
            this.stopped = false;
            this.taskId = MagicSpells.scheduleRepeatingTask(this, 0, LevitateSpell.this.tickRate);
            LevitateSpell.this.playTrackingLinePatterns(EffectPosition.DYNAMIC_CASTER_PROJECTILE_LINE, caster.getLocation(), target.getLocation(), (Entity)caster, target);
        }

        @Override
        public void run() {
            if (this.stopped) {
                return;
            }
            if (!this.caster.getWorld().equals(this.target.getWorld())) {
                return;
            }
            if (this.caster.getLocation().distanceSquared(this.target.getLocation()) > (double)LevitateSpell.this.maxDistanceSquared) {
                return;
            }
            if (this.caster.isDead() || !this.caster.isValid()) {
                this.stop();
                return;
            }
            if (LevitateSpell.this.distanceChange != 0.0f && this.distance > (double)LevitateSpell.this.minDistance) {
                this.distance -= (double)LevitateSpell.this.distanceChange;
                if (this.distance < (double)LevitateSpell.this.minDistance) {
                    this.distance = LevitateSpell.this.minDistance;
                }
            }
            this.target.setFallDistance(0.0f);
            Vector wantedLocation = this.caster.getEyeLocation().toVector().add(this.caster.getLocation().getDirection().multiply(this.distance)).add(new Vector(0.0f, LevitateSpell.this.yOffset, 0.0f));
            Vector v = wantedLocation.subtract(this.target.getLocation().toVector()).multiply((double)((float)LevitateSpell.this.tickRate / 25.0f) + 0.1);
            this.target.setVelocity(v);
            ++this.counter;
            if (this.duration > 0 && this.counter >= this.duration) {
                this.stop();
                LevitateSpell.this.levitating.remove(this.caster.getUniqueId());
            }
        }

        private void stop() {
            this.stopped = true;
            MagicSpells.cancelTask(this.taskId);
        }
    }

    public class DamageListener
    implements Listener {
        @EventHandler
        public void onEntityDamage(EntityDamageByEntityEvent event) {
            Entity entity = event.getEntity();
            if (!(entity instanceof Player)) {
                return;
            }
            if (!LevitateSpell.this.isLevitating((LivingEntity)entity)) {
                return;
            }
            ((Levitator)LevitateSpell.this.levitating.remove(entity.getUniqueId())).stop();
        }
    }

    public class SpellCastListener
    implements Listener {
        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onSpellCast(SpellCastEvent event) {
            LivingEntity caster = event.getCaster();
            if (!LevitateSpell.this.isLevitating(caster)) {
                return;
            }
            if (!LevitateSpell.this.filter.check(event.getSpell())) {
                return;
            }
            ((Levitator)LevitateSpell.this.levitating.remove(caster.getUniqueId())).stop();
        }
    }

    public class ItemSwitchListener
    implements Listener {
        @EventHandler
        public void onItemSwitch(PlayerItemHeldEvent event) {
            Player pl = event.getPlayer();
            if (!LevitateSpell.this.isLevitating((LivingEntity)pl)) {
                return;
            }
            ((Levitator)LevitateSpell.this.levitating.remove(pl.getUniqueId())).stop();
        }
    }
}

