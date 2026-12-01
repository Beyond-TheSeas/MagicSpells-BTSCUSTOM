/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.entity.Projectile
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageByEntityEvent
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDeathEvent
 *  org.bukkit.event.entity.EntityTeleportEvent
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerChangedWorldEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spelleffects.trackers.EffectTracker;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.LocationUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellFilter;
import com.nisovin.magicspells.util.SpellReagents;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.ValidTargetList;
import com.nisovin.magicspells.util.managers.BuffManager;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.EntityTeleportEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public abstract class BuffSpell
extends TargetedSpell
implements TargetedEntitySpell {
    protected BuffSpell thisSpell = this;
    protected Map<UUID, Integer> useCounter;
    protected Map<UUID, Long> durationEndTime;
    protected Map<UUID, LivingEntity> lastCaster;
    protected ValidTargetList targetList;
    protected float duration;
    protected String eqDuration;
    protected int numUses;
    protected int useCostInterval;
    protected SpellReagents reagents;
    protected boolean toggle;
    protected boolean targeted;
    protected boolean castWithItem;
    protected boolean castByCommand;
    protected boolean cancelOnJoin;
    protected boolean cancelOnDeath;
    protected boolean cancelOnLogout;
    protected boolean cancelOnTeleport;
    protected boolean cancelOnSpellCast;
    protected boolean cancelOnTakeDamage;
    protected boolean cancelOnGiveDamage;
    protected boolean cancelOnChangeWorld;
    protected boolean powerAffectsDuration;
    protected String strFade;
    protected String spellOnEndName;
    protected String spellOnCostName;
    protected String spellOnUseIncrementName;
    protected SpellFilter filter;
    protected Subspell spellOnEnd;
    protected Subspell spellOnCost;
    protected Subspell spellOnUseIncrement;

    public BuffSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (config.isList("spells." + this.internalName + '.' + "can-target")) {
            List<String> defaultTargets = this.getConfigStringList("can-target", null);
            if (defaultTargets.isEmpty()) {
                defaultTargets.add("players");
            }
            this.targetList = new ValidTargetList((Spell)this, defaultTargets, null);
        } else {
            this.targetList = new ValidTargetList((Spell)this, this.getConfigString("can-target", "players"), null);
        }
        this.duration = this.getConfigFloat("duration", 0.0f);
        this.numUses = this.getConfigInt("num-uses", 0);
        this.useCostInterval = this.getConfigInt("use-cost-interval", 0);
        this.reagents = this.getConfigReagents("use-cost");
        this.toggle = this.getConfigBoolean("toggle", true);
        this.targeted = this.getConfigBoolean("targeted", false);
        this.castWithItem = this.getConfigBoolean("can-cast-with-item", true);
        this.castByCommand = this.getConfigBoolean("can-cast-by-command", true);
        this.cancelOnJoin = this.getConfigBoolean("cancel-on-join", false);
        this.cancelOnDeath = this.getConfigBoolean("cancel-on-death", false);
        this.cancelOnLogout = this.getConfigBoolean("cancel-on-logout", false);
        this.cancelOnTeleport = this.getConfigBoolean("cancel-on-teleport", false);
        this.cancelOnSpellCast = this.getConfigBoolean("cancel-on-spell-cast", false);
        this.cancelOnTakeDamage = this.getConfigBoolean("cancel-on-take-damage", false);
        this.cancelOnGiveDamage = this.getConfigBoolean("cancel-on-give-damage", false);
        this.cancelOnChangeWorld = this.getConfigBoolean("cancel-on-change-world", false);
        this.powerAffectsDuration = this.getConfigBoolean("power-affects-duration", true);
        this.strFade = this.getConfigString("str-fade", "");
        this.spellOnEndName = this.getConfigString("spell-on-end", "");
        this.spellOnCostName = this.getConfigString("spell-on-cost", "");
        this.spellOnUseIncrementName = this.getConfigString("spell-on-use-increment", "");
        List<String> spells = this.getConfigStringList("spells", null);
        List<String> deniedSpells = this.getConfigStringList("denied-spells", null);
        List<String> tagList = this.getConfigStringList("spell-tags", null);
        List<String> deniedTagList = this.getConfigStringList("denied-spell-tags", null);
        this.filter = new SpellFilter(spells, deniedSpells, tagList, deniedTagList);
        if (this.cancelOnGiveDamage || this.cancelOnTakeDamage) {
            this.registerEvents(new DamageListener());
        }
        if (this.cancelOnDeath) {
            this.registerEvents(new DeathListener());
        }
        if (this.cancelOnTeleport) {
            this.registerEvents(new TeleportListener());
        }
        if (this.cancelOnChangeWorld) {
            this.registerEvents(new ChangeWorldListener());
        }
        if (this.cancelOnSpellCast) {
            this.registerEvents(new SpellCastListener());
        }
        if (this.cancelOnLogout) {
            this.registerEvents(new QuitListener());
        }
        if (this.cancelOnJoin) {
            this.registerEvents(new JoinListener());
        }
        this.registerEvents(new EntityListener());
        if (this.numUses > 0 || this.reagents != null && this.useCostInterval > 0) {
            this.useCounter = new HashMap<UUID, Integer>();
        }
        if (this.duration > 0.0f || this.eqDuration != null) {
            this.durationEndTime = new HashMap<UUID, Long>();
        }
        this.lastCaster = new HashMap<UUID, LivingEntity>();
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellOnUseIncrement = new Subspell(this.spellOnUseIncrementName);
        if (!this.spellOnUseIncrement.process()) {
            if (!this.spellOnUseIncrementName.isEmpty()) {
                MagicSpells.error("BuffSpell '" + this.internalName + "' has an invalid spell-on-use-increment defined!");
            }
            this.spellOnUseIncrement = null;
        }
        this.spellOnCost = new Subspell(this.spellOnCostName);
        if (!this.spellOnCost.process()) {
            if (!this.spellOnCostName.isEmpty()) {
                MagicSpells.error("BuffSpell '" + this.internalName + "' has an invalid spell-on-cost defined!");
            }
            this.spellOnCost = null;
        }
        this.spellOnEnd = new Subspell(this.spellOnEndName);
        if (!this.spellOnEnd.process()) {
            if (!this.spellOnEndName.isEmpty()) {
                MagicSpells.error("BuffSpell '" + this.internalName + "' has an invalid spell-on-end defined!");
            }
            this.spellOnEnd = null;
        }
    }

    @Override
    public boolean canCastWithItem() {
        return this.castWithItem;
    }

    @Override
    public boolean canCastByCommand() {
        return !this.castByCommand;
    }

    @Override
    public final Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        LivingEntity target;
        if (this.targeted) {
            TargetInfo<LivingEntity> targetInfo = this.getTargetedEntity(livingEntity, power);
            if (targetInfo == null) {
                return this.noTarget(livingEntity);
            }
            if (!this.targetList.canTarget((Entity)targetInfo.getTarget())) {
                return this.noTarget(livingEntity);
            }
            target = targetInfo.getTarget();
            power = targetInfo.getPower();
        } else {
            target = livingEntity;
        }
        Spell.PostCastAction action = this.activate(livingEntity, target, power, args2, state == Spell.SpellCastState.NORMAL);
        if (this.targeted && action == Spell.PostCastAction.HANDLE_NORMALLY) {
            this.sendMessages(livingEntity, target, args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return action;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        return this.activate(caster, target, power, MagicSpells.NULL_ARGS, true) == Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return this.activate(null, target, power, MagicSpells.NULL_ARGS, true) == Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private Spell.PostCastAction activate(LivingEntity caster, LivingEntity target, float power, String[] args2, boolean normal) {
        if (this.isActive(target) && this.toggle) {
            this.turnOff(target);
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        if (!normal) {
            return Spell.PostCastAction.HANDLE_NORMALLY;
        }
        boolean ok = this.isActive(target) ? this.recastBuff(target, power, args2) : this.castBuff(target, power, args2);
        if (!ok) {
            return Spell.PostCastAction.HANDLE_NORMALLY;
        }
        this.startSpellDuration(target, power);
        this.lastCaster.put(target.getUniqueId(), caster);
        if (caster != null) {
            this.playSpellEffects((Entity)caster, (Entity)target);
        } else {
            this.playSpellEffects(EffectPosition.TARGET, (Entity)target);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    public abstract boolean castBuff(LivingEntity var1, float var2, String[] var3);

    public boolean recastBuff(LivingEntity entity, float power, String[] args2) {
        this.stopEffects(entity);
        return true;
    }

    public void setAsEverlasting() {
        this.duration = 0.0f;
        this.eqDuration = null;
        this.numUses = 0;
        this.useCostInterval = 0;
    }

    private void startSpellDuration(LivingEntity livingEntity, float power) {
        if ((this.duration > 0.0f || this.eqDuration != null) && this.durationEndTime != null) {
            float dur = this.duration;
            if (this.eqDuration != null && livingEntity instanceof Player) {
                Expression exp = new Expression(MagicSpells.doSubjectVariableReplacements((Player)livingEntity, this.eqDuration));
                BigDecimal result = exp.eval().setScale(3, RoundingMode.HALF_UP);
                dur = Math.round(result.doubleValue());
            }
            if (this.powerAffectsDuration) {
                dur *= power;
            }
            this.durationEndTime.put(livingEntity.getUniqueId(), System.currentTimeMillis() + (long)Math.round(dur * 1000.0f));
            MagicSpells.scheduleDelayedTask(() -> {
                if (this.isExpired(livingEntity)) {
                    this.turnOff(livingEntity);
                }
            }, Math.round(dur * 20.0f) + 1);
        }
        this.playSpellEffectsBuff((Entity)livingEntity, entity -> this.thisSpell.isActiveAndNotExpired((LivingEntity)entity));
        BuffManager manager = MagicSpells.getBuffManager();
        if (manager != null) {
            manager.addBuff(livingEntity, this);
        }
    }

    public float getDuration(LivingEntity livingEntity) {
        if (this.durationEndTime == null) {
            return 0.0f;
        }
        if (!this.durationEndTime.containsKey(livingEntity.getUniqueId())) {
            return 0.0f;
        }
        return (float)(this.durationEndTime.get(livingEntity.getUniqueId()) - System.currentTimeMillis()) / 1000.0f;
    }

    public float getDuration() {
        return this.duration;
    }

    public LivingEntity getLastCaster(LivingEntity target) {
        return this.lastCaster.get(target.getUniqueId());
    }

    public boolean isExpired(LivingEntity entity) {
        if (this.duration <= 0.0f && this.eqDuration == null || this.durationEndTime == null) {
            return false;
        }
        if (entity == null) {
            return false;
        }
        Long endTime = this.durationEndTime.get(entity.getUniqueId());
        if (endTime == null) {
            return false;
        }
        return endTime <= System.currentTimeMillis();
    }

    public boolean isActiveAndNotExpired(LivingEntity entity) {
        if ((this.duration > 0.0f || this.eqDuration != null) && this.isExpired(entity)) {
            return false;
        }
        return this.isActive(entity);
    }

    public abstract boolean isActive(LivingEntity var1);

    protected int addUse(LivingEntity entity) {
        if (this.spellOnUseIncrement != null) {
            this.spellOnUseIncrement.cast(entity, 1.0f);
        }
        if (this.numUses > 0 || this.reagents != null && this.useCostInterval > 0) {
            Integer uses = this.useCounter.get(entity.getUniqueId());
            if (uses == null) {
                uses = 1;
            } else {
                Integer n = uses;
                Integer n2 = uses = Integer.valueOf(uses + 1);
            }
            if (this.numUses > 0 && uses >= this.numUses) {
                this.turnOff(entity);
            } else {
                this.useCounter.put(entity.getUniqueId(), uses);
            }
            return uses;
        }
        return 0;
    }

    protected boolean chargeUseCost(LivingEntity entity) {
        if (this.spellOnCost != null) {
            this.spellOnCost.cast(entity, 1.0f);
        }
        if (this.reagents == null) {
            return true;
        }
        if (this.useCostInterval <= 0) {
            return true;
        }
        if (this.useCounter == null) {
            return true;
        }
        Integer uses = this.useCounter.get(entity.getUniqueId());
        if (uses == null) {
            return true;
        }
        if (uses % this.useCostInterval != 0) {
            return true;
        }
        if (this.hasReagents(entity, this.reagents)) {
            this.removeReagents(entity, this.reagents);
            return true;
        }
        if (!this.hasReagents(entity, this.reagents)) {
            this.turnOff(entity);
            return false;
        }
        return true;
    }

    protected void addUseAndChargeCost(LivingEntity entity) {
        this.addUse(entity);
        this.chargeUseCost(entity);
    }

    public final void turnOff(LivingEntity entity) {
        BuffManager manager;
        if (!this.isActive(entity)) {
            return;
        }
        if (this.useCounter != null) {
            this.useCounter.remove(entity.getUniqueId());
        }
        if (this.durationEndTime != null) {
            this.durationEndTime.remove(entity.getUniqueId());
        }
        if ((manager = MagicSpells.getBuffManager()) != null) {
            manager.removeBuff(entity, this);
        }
        this.turnOffBuff(entity);
        this.playSpellEffects(EffectPosition.DISABLED, (Entity)entity);
        this.cancelEffects(EffectPosition.CASTER, entity.getUniqueId().toString());
        this.stopEffects(entity);
        if (this.spellOnEnd != null) {
            this.spellOnEnd.cast(entity, 1.0f);
        }
        this.sendMessage(this.strFade, entity, null);
    }

    public void stopEffects(LivingEntity livingEntity) {
        HashSet<EffectTracker> trackers = new HashSet<EffectTracker>(this.getEffectTrackers());
        for (EffectTracker tracker : trackers) {
            if (tracker.getEntity() != null && !tracker.getEntity().equals(livingEntity)) continue;
            tracker.stop();
            tracker.unregister();
        }
        trackers.clear();
    }

    public void stopAllEffects() {
        HashSet<EffectTracker> trackers = new HashSet<EffectTracker>(this.getEffectTrackers());
        this.getEffectTrackers().clear();
        for (EffectTracker effectTracker : trackers) {
            effectTracker.stop();
        }
        trackers.clear();
    }

    protected abstract void turnOffBuff(LivingEntity var1);

    @Override
    protected abstract void turnOff();

    @Override
    public boolean isBeneficialDefault() {
        return true;
    }

    public boolean isTargeted() {
        return this.targeted;
    }

    public class JoinListener
    implements Listener {
        @EventHandler
        public void onJoin(PlayerJoinEvent e) {
            Player pl = e.getPlayer();
            if (BuffSpell.this.isActiveAndNotExpired((LivingEntity)pl)) {
                BuffSpell.this.turnOff((LivingEntity)pl);
            }
        }
    }

    public class QuitListener
    implements Listener {
        @EventHandler(priority=EventPriority.MONITOR)
        public void onQuit(PlayerQuitEvent e) {
            Player pl = e.getPlayer();
            if (BuffSpell.this.isActiveAndNotExpired((LivingEntity)pl)) {
                BuffSpell.this.turnOff((LivingEntity)pl);
            }
        }
    }

    public class SpellCastListener
    implements Listener {
        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onSpellCast(SpellCastEvent e) {
            if (BuffSpell.this.thisSpell == e.getSpell()) {
                return;
            }
            if (e.getSpellCastState() != Spell.SpellCastState.NORMAL) {
                return;
            }
            if (!BuffSpell.this.isActiveAndNotExpired(e.getCaster())) {
                return;
            }
            if (BuffSpell.this.filter.check(e.getSpell())) {
                BuffSpell.this.turnOff(e.getCaster());
            }
        }
    }

    public class ChangeWorldListener
    implements Listener {
        @EventHandler(priority=EventPriority.LOWEST)
        public void onChangeWorld(PlayerChangedWorldEvent e) {
            Player pl = e.getPlayer();
            if (BuffSpell.this.isActiveAndNotExpired((LivingEntity)pl)) {
                BuffSpell.this.turnOff((LivingEntity)pl);
            }
        }
    }

    public class TeleportListener
    implements Listener {
        @EventHandler(priority=EventPriority.LOWEST, ignoreCancelled=true)
        public void onTeleport(EntityTeleportEvent e) {
            Location locationTo;
            if (!(e.getEntity() instanceof LivingEntity)) {
                return;
            }
            LivingEntity entity = (LivingEntity)e.getEntity();
            if (!BuffSpell.this.isActiveAndNotExpired(entity)) {
                return;
            }
            Location locationFrom = e.getFrom();
            if (LocationUtil.differentWorldDistanceGreaterThan(locationFrom, locationTo = e.getTo(), 5.0)) {
                BuffSpell.this.turnOff(entity);
            }
        }
    }

    public class DeathListener
    implements Listener {
        @EventHandler
        public void onPlayerDeath(PlayerDeathEvent event) {
            Player pl = event.getEntity();
            if (!BuffSpell.this.isActiveAndNotExpired((LivingEntity)pl)) {
                return;
            }
            BuffSpell.this.turnOff((LivingEntity)pl);
        }
    }

    public class EntityListener
    implements Listener {
        @EventHandler
        public void onEntityDeath(EntityDeathEvent event) {
            LivingEntity entity = event.getEntity();
            if (entity instanceof Player) {
                return;
            }
            if (!BuffSpell.this.isActiveAndNotExpired(entity)) {
                return;
            }
            BuffSpell.this.turnOff(entity);
        }
    }

    public class DamageListener
    implements Listener {
        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onEntityDamage(EntityDamageEvent e) {
            LivingEntity shooter;
            Entity entity = e.getEntity();
            if (!BuffSpell.this.cancelOnTakeDamage) {
                return;
            }
            if (entity instanceof LivingEntity && BuffSpell.this.isActiveAndNotExpired((LivingEntity)entity)) {
                BuffSpell.this.turnOff((LivingEntity)entity);
                return;
            }
            if (!(e instanceof EntityDamageByEntityEvent)) {
                return;
            }
            EntityDamageByEntityEvent evt = (EntityDamageByEntityEvent)e;
            Entity damager = evt.getDamager();
            if (damager instanceof LivingEntity && BuffSpell.this.isActiveAndNotExpired((LivingEntity)damager)) {
                BuffSpell.this.turnOff((LivingEntity)damager);
                return;
            }
            if (damager instanceof Projectile && ((Projectile)damager).getShooter() instanceof LivingEntity && BuffSpell.this.isActiveAndNotExpired(shooter = (LivingEntity)((Projectile)damager).getShooter())) {
                BuffSpell.this.turnOff(shooter);
            }
        }
    }
}

