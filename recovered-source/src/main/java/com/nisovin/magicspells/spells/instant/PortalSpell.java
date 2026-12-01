/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.player.PlayerMoveEvent
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.spells.instant.MarkSpell;
import com.nisovin.magicspells.util.BoundingBox;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellReagents;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;

public class PortalSpell
extends InstantSpell {
    private final String firstMarkSpellName = this.getConfigString("mark-spell", "");
    private final String secondMarkSpellName = this.getConfigString("second-mark-spell", "");
    private MarkSpell firstMark;
    private MarkSpell secondMark;
    private final SpellReagents teleportCost = this.getConfigReagents("teleport-cost");
    private final int duration = this.getConfigInt("duration", 400);
    private int minDistanceSq = this.getConfigInt("min-distance", 10);
    private int maxDistanceSq = this.getConfigInt("max-distance", 0);
    private final int effectInterval = this.getConfigInt("effect-interval", 10);
    private final int teleportCooldown = this.getConfigInt("teleport-cooldown", 5) * 1000;
    private final float vertRadius;
    private final float horizRadius = this.getConfigFloat("horiz-radius", 1.0f);
    private final boolean allowReturn;
    private final boolean tpOtherPlayers;
    private boolean usingSecondMarkSpell;
    private final boolean chargeCostToTeleporter;
    private final String strNoMark;
    private final String strTooFar;
    private final String strTooClose;
    private final String strTeleportCostFail;
    private final String strTeleportCooldownFail;

    public PortalSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        this.vertRadius = this.getConfigFloat("vert-radius", 1.0f);
        this.allowReturn = this.getConfigBoolean("allow-return", true);
        this.tpOtherPlayers = this.getConfigBoolean("teleport-other-players", true);
        this.chargeCostToTeleporter = this.getConfigBoolean("charge-cost-to-teleporter", false);
        this.strNoMark = this.getConfigString("str-no-mark", "You have not marked a location to make a portal to.");
        this.strTooFar = this.getConfigString("str-too-far", "You are too far away from your marked location.");
        this.strTooClose = this.getConfigString("str-too-close", "You are too close to your marked location.");
        this.strTeleportCostFail = this.getConfigString("str-teleport-cost-fail", "");
        this.strTeleportCooldownFail = this.getConfigString("str-teleport-cooldown-fail", "");
        this.minDistanceSq *= this.minDistanceSq;
        this.maxDistanceSq *= this.maxDistanceSq;
    }

    @Override
    public void initialize() {
        super.initialize();
        Spell spell = MagicSpells.getSpellByInternalName(this.firstMarkSpellName);
        if (spell != null && spell instanceof MarkSpell) {
            this.firstMark = (MarkSpell)spell;
        } else {
            MagicSpells.error("PortalSpell '" + this.internalName + "' has an invalid mark-spell defined!");
        }
        this.usingSecondMarkSpell = false;
        if (!this.secondMarkSpellName.isEmpty()) {
            spell = MagicSpells.getSpellByInternalName(this.secondMarkSpellName);
            if (spell != null && spell instanceof MarkSpell) {
                this.secondMark = (MarkSpell)spell;
                this.usingSecondMarkSpell = true;
            } else {
                MagicSpells.error("PortalSpell '" + this.internalName + "' has an invalid second-mark-spell defined!");
            }
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL) {
            Location locSecond;
            Location loc = this.firstMark.getEffectiveMark(livingEntity);
            if (loc == null) {
                this.sendMessage(this.strNoMark, livingEntity, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (this.usingSecondMarkSpell) {
                locSecond = this.secondMark.getEffectiveMark(livingEntity);
                if (locSecond == null) {
                    this.sendMessage(this.strNoMark, livingEntity, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
            } else {
                locSecond = livingEntity.getLocation();
            }
            double distanceSq = 0.0;
            if (this.maxDistanceSq > 0) {
                if (!loc.getWorld().equals(locSecond.getWorld())) {
                    this.sendMessage(this.strTooFar, livingEntity, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
                distanceSq = locSecond.distanceSquared(loc);
                if (distanceSq > (double)this.maxDistanceSq) {
                    this.sendMessage(this.strTooFar, livingEntity, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
            }
            if (this.minDistanceSq > 0 && loc.getWorld().equals(locSecond.getWorld())) {
                if (distanceSq == 0.0) {
                    distanceSq = locSecond.distanceSquared(loc);
                }
                if (distanceSq < (double)this.minDistanceSq) {
                    this.sendMessage(this.strTooClose, livingEntity, args2);
                    return Spell.PostCastAction.ALREADY_HANDLED;
                }
            }
            new PortalLink(this, livingEntity, loc, locSecond);
            this.playSpellEffects(EffectPosition.CASTER, (Entity)livingEntity);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private class PortalLink
    implements Listener {
        private PortalSpell spell;
        private LivingEntity caster;
        private Location loc1;
        private Location loc2;
        private BoundingBox box1;
        private BoundingBox box2;
        private int taskId1 = -1;
        private int taskId2 = -1;
        private Map<String, Long> cooldownUntil;

        private PortalLink(PortalSpell spell, LivingEntity caster, Location loc1, Location loc2) {
            this.spell = spell;
            this.caster = caster;
            this.loc1 = loc1;
            this.loc2 = loc2;
            this.box1 = new BoundingBox(loc1, (double)spell.horizRadius, (double)spell.vertRadius);
            this.box2 = new BoundingBox(loc2, (double)spell.horizRadius, (double)spell.vertRadius);
            this.cooldownUntil = new HashMap<String, Long>();
            this.cooldownUntil.put(caster.getName(), System.currentTimeMillis() + (long)spell.teleportCooldown);
            PortalSpell.this.registerEvents(this);
            this.startTasks();
        }

        private void startTasks() {
            if (this.spell.effectInterval > 0) {
                this.taskId1 = MagicSpells.scheduleRepeatingTask(() -> {
                    if (this.caster.isValid()) {
                        PortalSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.loc1);
                        PortalSpell.this.playSpellEffects(EffectPosition.SPECIAL, this.loc2);
                    } else {
                        this.disable();
                    }
                }, this.spell.effectInterval, this.spell.effectInterval);
            }
            this.taskId2 = MagicSpells.scheduleDelayedTask(this::disable, this.spell.duration);
        }

        @EventHandler(priority=EventPriority.NORMAL, ignoreCancelled=true)
        private void onMove(PlayerMoveEvent event) {
            if (!PortalSpell.this.tpOtherPlayers && !event.getPlayer().equals(this.caster)) {
                return;
            }
            if (!this.caster.isValid()) {
                this.disable();
                return;
            }
            Player player = event.getPlayer();
            if (this.box1.contains(event.getTo())) {
                if (this.checkTeleport((LivingEntity)player)) {
                    Location loc = this.loc2.clone();
                    loc.setYaw(player.getLocation().getYaw());
                    loc.setPitch(player.getLocation().getPitch());
                    event.setTo(loc);
                    PortalSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)player);
                }
            } else if (this.spell.allowReturn && this.box2.contains(event.getTo()) && this.checkTeleport((LivingEntity)player)) {
                Location loc = this.loc1.clone();
                loc.setYaw(player.getLocation().getYaw());
                loc.setPitch(player.getLocation().getPitch());
                event.setTo(loc);
                PortalSpell.this.playSpellEffects(EffectPosition.TARGET, (Entity)player);
            }
        }

        /*
         * Enabled aggressive block sorting
         */
        private boolean checkTeleport(LivingEntity livingEntity) {
            if (this.cooldownUntil.containsKey(livingEntity.getName()) && this.cooldownUntil.get(livingEntity.getName()) > System.currentTimeMillis()) {
                PortalSpell.this.sendMessage(PortalSpell.this.strTeleportCooldownFail, livingEntity, MagicSpells.NULL_ARGS);
                return false;
            }
            this.cooldownUntil.put(livingEntity.getName(), System.currentTimeMillis() + (long)PortalSpell.this.teleportCooldown);
            LivingEntity payer = null;
            if (this.spell.teleportCost != null) {
                if (this.spell.chargeCostToTeleporter) {
                    if (!PortalSpell.this.hasReagents(livingEntity, this.spell.teleportCost)) {
                        PortalSpell.this.sendMessage(this.spell.strTeleportCostFail, livingEntity, MagicSpells.NULL_ARGS);
                        return false;
                    }
                    payer = livingEntity;
                } else {
                    if (!PortalSpell.this.hasReagents(this.caster, this.spell.teleportCost)) {
                        PortalSpell.this.sendMessage(this.spell.strTeleportCostFail, livingEntity, MagicSpells.NULL_ARGS);
                        return false;
                    }
                    payer = this.caster;
                }
                if (payer == null) {
                    return false;
                }
            }
            SpellTargetEvent event = new SpellTargetEvent(this.spell, this.caster, livingEntity, 1.0f);
            Bukkit.getPluginManager().callEvent((Event)event);
            if (payer != null) {
                PortalSpell.this.removeReagents(payer, this.spell.teleportCost);
            }
            return true;
        }

        private void disable() {
            PortalSpell.this.unregisterEvents(this);
            PortalSpell.this.playSpellEffects(EffectPosition.DELAYED, this.loc1);
            PortalSpell.this.playSpellEffects(EffectPosition.DELAYED, this.loc2);
            if (this.taskId1 > 0) {
                MagicSpells.cancelTask(this.taskId1);
            }
            if (this.taskId2 > 0) {
                MagicSpells.cancelTask(this.taskId2);
            }
            this.caster = null;
            this.spell = null;
            this.loc1 = null;
            this.loc2 = null;
            this.box1 = null;
            this.box2 = null;
            this.cooldownUntil.clear();
            this.cooldownUntil = null;
        }
    }
}

