/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 */
package com.nisovin.magicspells.spells;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellCastedEvent;
import com.nisovin.magicspells.events.SpellEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.events.SpellTargetLocationEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.spells.ExternalCommandSpell;
import com.nisovin.magicspells.spells.passive.util.PassiveListener;
import com.nisovin.magicspells.util.CastItem;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetList;
import com.nisovin.magicspells.util.compat.EventUtil;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;

public class PassiveSpell
extends Spell {
    private final Random random = new Random();
    private final List<PassiveListener> passiveListeners = new ArrayList<PassiveListener>();
    private List<Subspell> spells;
    private final List<String> triggers = this.getConfigStringList("triggers", null);
    private final List<String> spellNames = this.getConfigStringList("spells", null);
    private final ValidTargetList triggerList;
    private final int delay;
    private final float chance;
    private boolean disabled = false;
    private final boolean ignoreCancelled;
    private final boolean castWithoutTarget;
    private final boolean sendFailureMessages;
    private final boolean cancelDefaultAction;
    private final boolean requireCancelledEvent;
    private final boolean cancelDefaultActionWhenCastFails;

    public PassiveSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (config.isList("spells." + this.internalName + '.' + "can-trigger")) {
            List<String> defaultTargets = this.getConfigStringList("can-trigger", null);
            if (defaultTargets.isEmpty()) {
                defaultTargets.add("players");
            }
            this.triggerList = new ValidTargetList((Spell)this, defaultTargets, null);
        } else {
            this.triggerList = new ValidTargetList((Spell)this, this.getConfigString("can-trigger", "players"), null);
        }
        this.delay = this.getConfigInt("delay", -1);
        this.chance = this.getConfigFloat("chance", 100.0f) / 100.0f;
        this.ignoreCancelled = this.getConfigBoolean("ignore-cancelled", true);
        this.castWithoutTarget = this.getConfigBoolean("cast-without-target", false);
        this.sendFailureMessages = this.getConfigBoolean("send-failure-messages", false);
        this.cancelDefaultAction = this.getConfigBoolean("cancel-default-action", false);
        this.requireCancelledEvent = this.getConfigBoolean("require-cancelled-event", false);
        this.cancelDefaultActionWhenCastFails = this.getConfigBoolean("cancel-default-action-when-cast-fails", false);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spells = new ArrayList<Subspell>();
        if (this.spellNames != null) {
            for (String spellName : this.spellNames) {
                Subspell spell = new Subspell(spellName);
                if (!spell.process()) {
                    MagicSpells.error("PassiveSpell '" + this.internalName + "' has an invalid spell listed: " + spellName);
                    continue;
                }
                this.spells.add(spell);
            }
        }
        if (this.spells.isEmpty()) {
            MagicSpells.error("PassiveSpell '" + this.internalName + "' has no spells defined!");
        }
    }

    @Override
    public void turnOff() {
        super.turnOff();
        for (PassiveListener listener : this.passiveListeners) {
            listener.turnOff();
            HandlerList.unregisterAll((Listener)listener);
        }
    }

    public void initializeListeners() {
        int trigCount = 0;
        if (this.triggers == null) {
            MagicSpells.error("PassiveSpell '" + this.internalName + "' has no triggers defined!");
            return;
        }
        Iterator<String> iterator2 = this.triggers.iterator();
        while (iterator2.hasNext()) {
            PassiveListener listener;
            String priorityName;
            String trigger;
            String type = trigger = iterator2.next();
            String args2 = null;
            if (trigger.contains(" ")) {
                String[] data = Util.splitParams(trigger, 2);
                type = data[0];
                args2 = data[1];
            }
            type = type.toLowerCase();
            EventPriority priority = MagicSpells.getPassiveManager().getEventPriorityFromName(type);
            if (priority == null) {
                priority = EventPriority.NORMAL;
            }
            if ((priorityName = MagicSpells.getPassiveManager().getEventPriorityName(priority)) != null) {
                type = type.replace(priorityName, "");
            }
            if ((listener = MagicSpells.getPassiveManager().getListenerByName(type)) == null) {
                MagicSpells.error("PassiveSpell '" + this.internalName + "' has an invalid trigger defined: " + type);
                continue;
            }
            listener.setPassiveSpell(this);
            listener.setEventPriority(priority);
            listener.initialize(args2);
            MagicSpells.registerEvents(listener, priority);
            ++trigCount;
        }
        if (trigCount == 0) {
            MagicSpells.error("PassiveSpell '" + this.internalName + "' has no triggers defined!");
        }
    }

    public List<PassiveListener> getPassiveListeners() {
        return this.passiveListeners;
    }

    public List<Subspell> getActivatedSpells() {
        return this.spells;
    }

    public ValidTargetList getTriggerList() {
        return this.triggerList;
    }

    public boolean cancelDefaultAction() {
        return this.cancelDefaultAction;
    }

    public boolean cancelDefaultActionWhenCastFails() {
        return this.cancelDefaultActionWhenCastFails;
    }

    public boolean ignoreCancelled() {
        return this.ignoreCancelled;
    }

    public boolean requireCancelledEvent() {
        return this.requireCancelledEvent;
    }

    @Override
    public boolean canBind(CastItem item) {
        return false;
    }

    @Override
    public boolean canCastWithItem() {
        return false;
    }

    @Override
    public boolean canCastByCommand() {
        return true;
    }

    private boolean isActuallyNonTargeted(Spell spell) {
        if (spell instanceof ExternalCommandSpell) {
            return !((ExternalCommandSpell)spell).requiresPlayerTarget();
        }
        if (spell instanceof BuffSpell) {
            return !((BuffSpell)spell).isTargeted();
        }
        return false;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        return Spell.PostCastAction.ALREADY_HANDLED;
    }

    public boolean activate(LivingEntity caster) {
        return this.activate(caster, null, null);
    }

    public boolean activate(LivingEntity caster, float power) {
        return this.activate(caster, null, null, power);
    }

    public boolean activate(LivingEntity caster, LivingEntity target) {
        return this.activate(caster, target, null, 1.0f);
    }

    public boolean activate(LivingEntity caster, Location location) {
        return this.activate(caster, null, location, 1.0f);
    }

    public boolean activate(LivingEntity caster, LivingEntity target, Location location) {
        return this.activate(caster, target, location, 1.0f);
    }

    public boolean activate(LivingEntity caster, LivingEntity target, Location location, float power) {
        if (this.delay < 0) {
            return this.activateSpells(caster, target, location, power);
        }
        MagicSpells.scheduleDelayedTask(() -> this.activateSpells(caster, target, location, power), this.delay);
        return false;
    }

    private boolean activateSpells(LivingEntity caster, LivingEntity target, Location location, float basePower) {
        if (!this.triggerList.canTarget((Entity)caster, true)) {
            return false;
        }
        Spell.SpellCastState state = this.getCastState(caster);
        if (caster instanceof Player) {
            MagicSpells.debug(3, "Activating passive spell '" + this.name + "' for player " + caster.getName() + " (state: " + (Object)((Object)state) + ')');
        } else {
            MagicSpells.debug(3, "Activating passive spell '" + this.name + "' for livingEntity " + caster.getUniqueId() + " (state: " + (Object)((Object)state) + ')');
        }
        if (state != Spell.SpellCastState.NORMAL && this.sendFailureMessages) {
            if (state == Spell.SpellCastState.ON_COOLDOWN) {
                this.sendMessage(this.strOnCooldown, caster, null, "%c", Math.round(this.getCooldown(caster)) + "");
                return false;
            }
            if (state == Spell.SpellCastState.MISSING_REAGENTS) {
                MagicSpells.sendMessage(this.strMissingReagents, caster, MagicSpells.NULL_ARGS);
                if (MagicSpells.showStrCostOnMissingReagents() && this.strCost != null && !this.strCost.isEmpty()) {
                    MagicSpells.sendMessage("    (" + this.strCost + ')', caster, MagicSpells.NULL_ARGS);
                }
            }
            return false;
        }
        if (this.disabled || (double)this.chance < 0.999 && this.random.nextFloat() > this.chance || state != Spell.SpellCastState.NORMAL) {
            return false;
        }
        this.disabled = true;
        SpellCastEvent castEvent = new SpellCastEvent(this, caster, Spell.SpellCastState.NORMAL, basePower, null, this.cooldown, this.reagents.clone(), 0);
        EventUtil.call(castEvent);
        if (castEvent.isCancelled() || castEvent.getSpellCastState() != Spell.SpellCastState.NORMAL) {
            MagicSpells.debug(3, "   Passive spell cancelled");
            this.disabled = false;
            return false;
        }
        if (castEvent.haveReagentsChanged() && !this.hasReagents(caster, castEvent.getReagents())) {
            this.disabled = false;
            return false;
        }
        this.setCooldown(caster, castEvent.getCooldown());
        basePower = castEvent.getPower();
        boolean spellEffectsDone = false;
        for (Subspell spell : this.spells) {
            SpellEvent targetEvent;
            MagicSpells.debug(3, "    Casting spell effect '" + spell.getSpell().getName() + '\'');
            if (this.castWithoutTarget) {
                MagicSpells.debug(3, "    Casting without target");
                spell.cast(caster, basePower);
                if (spellEffectsDone) continue;
                this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
                spellEffectsDone = true;
                continue;
            }
            if (spell.isTargetedEntitySpell() && target != null && !this.isActuallyNonTargeted(spell.getSpell())) {
                MagicSpells.debug(3, "    Casting at entity");
                SpellTargetEvent targetEvent2 = new SpellTargetEvent(this, caster, target, basePower);
                EventUtil.call(targetEvent2);
                if (targetEvent2.isCancelled()) {
                    MagicSpells.debug(3, "      Target cancelled (TE)");
                    continue;
                }
                target = targetEvent2.getTarget();
                spell.castAtEntity(caster, target, targetEvent2.getPower());
                if (spellEffectsDone) continue;
                this.playSpellEffects((Entity)caster, (Entity)target);
                spellEffectsDone = true;
                continue;
            }
            if (spell.isTargetedLocationSpell() && (location != null || target != null)) {
                MagicSpells.debug(3, "    Casting at location");
                Location loc = null;
                if (location != null) {
                    loc = location;
                } else if (target != null) {
                    loc = target.getLocation();
                }
                if (loc == null) continue;
                targetEvent = new SpellTargetLocationEvent(this, caster, loc, basePower);
                EventUtil.call(targetEvent);
                if (((SpellTargetLocationEvent)targetEvent).isCancelled()) {
                    MagicSpells.debug(3, "      Target cancelled (TL)");
                    continue;
                }
                loc = ((SpellTargetLocationEvent)targetEvent).getTargetLocation();
                spell.castAtLocation(caster, loc, ((SpellTargetLocationEvent)targetEvent).getPower());
                if (spellEffectsDone) continue;
                this.playSpellEffects((Entity)caster, loc);
                spellEffectsDone = true;
                continue;
            }
            MagicSpells.debug(3, "    Casting normally");
            float power = basePower;
            if (target != null) {
                targetEvent = new SpellTargetEvent(this, caster, target, power);
                EventUtil.call(targetEvent);
                if (((SpellTargetEvent)targetEvent).isCancelled()) {
                    MagicSpells.debug(3, "      Target cancelled (UE)");
                    continue;
                }
                power = ((SpellTargetEvent)targetEvent).getPower();
            } else if (location != null) {
                targetEvent = new SpellTargetLocationEvent(this, caster, location, basePower);
                EventUtil.call(targetEvent);
                if (((SpellTargetLocationEvent)targetEvent).isCancelled()) {
                    MagicSpells.debug(3, "      Target cancelled (UL)");
                    continue;
                }
                power = ((SpellTargetLocationEvent)targetEvent).getPower();
            }
            spell.cast(caster, power);
            if (spellEffectsDone) continue;
            this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
            spellEffectsDone = true;
        }
        this.removeReagents(caster, castEvent.getReagents());
        this.sendMessage(this.strCastSelf, caster, MagicSpells.NULL_ARGS);
        SpellCastedEvent castedEvent = new SpellCastedEvent(this, caster, Spell.SpellCastState.NORMAL, basePower, null, castEvent.getCooldown(), castEvent.getReagents(), Spell.PostCastAction.HANDLE_NORMALLY);
        EventUtil.call(castedEvent);
        this.disabled = false;
        return true;
    }
}

