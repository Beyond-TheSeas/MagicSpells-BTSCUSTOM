/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerInteractEntityEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.inventory.EquipmentSlot
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.plugin.Plugin;

public class RitualSpell
extends InstantSpell {
    private final Map<Player, ActiveRitual> activeRituals = new HashMap<Player, ActiveRitual>();
    private final int tickInterval = this.getConfigInt("tick-interval", 5);
    private final int effectInterval = this.getConfigInt("effect-interval", 20);
    private final int ritualDuration = this.getConfigInt("ritual-duration", 200);
    private final int reqParticipants = this.getConfigInt("req-participants", 3);
    private final boolean setCooldownForAll = this.getConfigBoolean("set-cooldown-for-all", true);
    private final boolean showProgressOnExpBar = this.getConfigBoolean("show-progress-on-exp-bar", true);
    private final boolean setCooldownImmediately = this.getConfigBoolean("set-cooldown-immediately", true);
    private final boolean needSpellToParticipate = this.getConfigBoolean("need-spell-to-participate", false);
    private final boolean chargeReagentsImmediately = this.getConfigBoolean("charge-reagents-immediately", true);
    private final String spellToCastName = this.getConfigString("spell", "");
    private Spell spellToCast;
    private final String strRitualLeft = this.getConfigString("str-ritual-left", "");
    private final String strRitualJoined = this.getConfigString("str-ritual-joined", "");
    private final String strRitualFailed = this.getConfigString("str-ritual-failed", "");
    private final String strRitualSuccess = this.getConfigString("str-ritual-success", "");
    private final String strRitualInterrupted = this.getConfigString("str-ritual-interrupted", "");

    public RitualSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.spellToCast = MagicSpells.getSpellByInternalName(this.spellToCastName);
        if (this.spellToCast == null) {
            MagicSpells.error("RitualSpell '" + this.internalName + "' has an invalid spell defined!");
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (this.spellToCast == null || !(livingEntity instanceof Player)) {
            return Spell.PostCastAction.ALREADY_HANDLED;
        }
        Player player = (Player)livingEntity;
        if (this.activeRituals.containsKey(player)) {
            ActiveRitual channel = this.activeRituals.remove(player);
            channel.stop(this.strRitualInterrupted);
        }
        if (state == Spell.SpellCastState.NORMAL) {
            this.activeRituals.put(player, new ActiveRitual(player, power, args2));
            if (!this.chargeReagentsImmediately && !this.setCooldownImmediately) {
                return Spell.PostCastAction.MESSAGES_ONLY;
            }
            if (!this.chargeReagentsImmediately) {
                return Spell.PostCastAction.NO_REAGENTS;
            }
            if (!this.setCooldownImmediately) {
                return Spell.PostCastAction.NO_COOLDOWN;
            }
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onPlayerInteract(PlayerInteractEntityEvent event) {
        if (!(event.getRightClicked() instanceof Player)) {
            return;
        }
        if (event.getHand().equals((Object)EquipmentSlot.OFF_HAND)) {
            return;
        }
        ActiveRitual channel = this.activeRituals.get(event.getRightClicked());
        if (channel == null) {
            return;
        }
        if (!this.needSpellToParticipate || this.hasThisSpell(event.getPlayer())) {
            channel.addChanneler(event.getPlayer());
            this.sendMessage(this.strRitualJoined, (LivingEntity)event.getPlayer(), MagicSpells.NULL_ARGS);
        }
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        for (ActiveRitual ritual : this.activeRituals.values()) {
            if (!ritual.isChanneler(event.getPlayer())) continue;
            ritual.stop(this.strInterrupted);
        }
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onPlayerDeath(PlayerDeathEvent event) {
        for (ActiveRitual ritual : this.activeRituals.values()) {
            if (!ritual.isChanneler(event.getEntity())) continue;
            ritual.stop(this.strInterrupted);
        }
    }

    private boolean hasThisSpell(Player player) {
        return MagicSpells.getSpellbook(player).hasSpell(this);
    }

    private class ActiveRitual
    implements Runnable {
        private final Player caster;
        private final float power;
        private final String[] args;
        private int duration = 0;
        private final int taskId;
        private final Map<Player, Location> channelers;

        private ActiveRitual(Player caster, float power, String[] args2) {
            this.caster = caster;
            this.power = power;
            this.args = args2;
            this.channelers = new HashMap<Player, Location>();
            this.channelers.put(caster, caster.getLocation());
            this.taskId = Bukkit.getScheduler().scheduleSyncRepeatingTask((Plugin)MagicSpells.plugin, (Runnable)this, (long)RitualSpell.this.tickInterval, (long)RitualSpell.this.tickInterval);
            if (RitualSpell.this.showProgressOnExpBar) {
                MagicSpells.getExpBarManager().lock(caster, this);
            }
            RitualSpell.this.playSpellEffects(EffectPosition.CASTER, (Entity)caster);
        }

        private void addChanneler(Player player) {
            if (this.channelers.containsKey(player)) {
                return;
            }
            this.channelers.put(player, player.getLocation());
            if (RitualSpell.this.showProgressOnExpBar) {
                MagicSpells.getExpBarManager().lock(player, this);
            }
            RitualSpell.this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
        }

        private void removeChanneler(Player player) {
            this.channelers.remove(player);
        }

        private boolean isChanneler(Player player) {
            return this.channelers.containsKey(player);
        }

        @Override
        public void run() {
            this.duration += RitualSpell.this.tickInterval;
            int count = this.channelers.size();
            boolean interrupted = false;
            Iterator<Map.Entry<Player, Location>> iter = this.channelers.entrySet().iterator();
            while (iter.hasNext()) {
                Player player = iter.next().getKey();
                Location oldloc = this.channelers.get(player);
                Location newloc = player.getLocation();
                if (!player.isOnline() || player.isDead() || Math.abs(oldloc.getX() - newloc.getX()) > 0.2 || Math.abs(oldloc.getY() - newloc.getY()) > 0.2 || Math.abs(oldloc.getZ() - newloc.getZ()) > 0.2) {
                    if (player.equals(this.caster)) {
                        interrupted = true;
                        break;
                    }
                    iter.remove();
                    --count;
                    this.resetManaBar(player);
                    if (RitualSpell.this.strRitualLeft.isEmpty()) continue;
                    RitualSpell.this.sendMessage(RitualSpell.this.strRitualLeft, (LivingEntity)player, MagicSpells.NULL_ARGS);
                    continue;
                }
                if (RitualSpell.this.showProgressOnExpBar) {
                    MagicSpells.getExpBarManager().update(player, count, (float)this.duration / (float)RitualSpell.this.ritualDuration, this);
                }
                if (this.duration % RitualSpell.this.effectInterval != 0) continue;
                RitualSpell.this.playSpellEffects(EffectPosition.CASTER, (Entity)player);
            }
            if (interrupted) {
                this.stop(RitualSpell.this.strRitualInterrupted);
                if (RitualSpell.this.spellOnInterrupt != null && this.caster.isValid()) {
                    RitualSpell.this.spellOnInterrupt.castSpell((LivingEntity)this.caster, Spell.SpellCastState.NORMAL, this.power, MagicSpells.NULL_ARGS);
                }
            }
            if (this.duration >= RitualSpell.this.ritualDuration) {
                if (count >= RitualSpell.this.reqParticipants && !this.caster.isDead() && this.caster.isOnline()) {
                    if (RitualSpell.this.chargeReagentsImmediately || RitualSpell.this.hasReagents((LivingEntity)this.caster)) {
                        this.stop(RitualSpell.this.strRitualSuccess);
                        RitualSpell.this.playSpellEffects(EffectPosition.DELAYED, (Entity)this.caster);
                        Spell.PostCastAction action = RitualSpell.this.spellToCast.castSpell((LivingEntity)this.caster, Spell.SpellCastState.NORMAL, this.power, this.args);
                        if (!RitualSpell.this.chargeReagentsImmediately && action.chargeReagents()) {
                            RitualSpell.this.removeReagents((LivingEntity)this.caster);
                        }
                        if (!RitualSpell.this.setCooldownImmediately && action.setCooldown()) {
                            RitualSpell.this.setCooldown((LivingEntity)this.caster, RitualSpell.this.cooldown);
                        }
                        if (RitualSpell.this.setCooldownForAll && action.setCooldown()) {
                            for (Player p : this.channelers.keySet()) {
                                RitualSpell.this.setCooldown((LivingEntity)p, RitualSpell.this.cooldown);
                            }
                        }
                    } else {
                        this.stop(RitualSpell.this.strRitualFailed);
                    }
                } else {
                    this.stop(RitualSpell.this.strRitualFailed);
                }
            }
        }

        private void stop(String message) {
            for (Player player : this.channelers.keySet()) {
                RitualSpell.this.sendMessage(message, (LivingEntity)player, MagicSpells.NULL_ARGS);
                this.resetManaBar(player);
            }
            this.channelers.clear();
            Bukkit.getScheduler().cancelTask(this.taskId);
            RitualSpell.this.activeRituals.remove(this.caster);
        }

        private void resetManaBar(Player player) {
            MagicSpells.getExpBarManager().unlock(player, this);
            MagicSpells.getExpBarManager().update(player, player.getLevel(), player.getExp());
            if (MagicSpells.getManaHandler() != null) {
                MagicSpells.getManaHandler().showMana(player);
            }
        }
    }
}

