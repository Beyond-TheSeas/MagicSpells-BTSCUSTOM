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
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerTeleportEvent
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells.spells.instant;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spells.InstantSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.util.Vector;

public class FlightPathSpell
extends InstantSpell {
    private FlightHandler flightHandler;
    private final float speed = this.getConfigFloat("speed", 1.5f);
    private final float targetX = this.getConfigFloat("x", 0.0f);
    private final float targetZ = this.getConfigFloat("z", 0.0f);
    private final int interval = this.getConfigInt("interval", 5);
    private final int cruisingAltitude = this.getConfigInt("cruising-altitude", 150);

    public FlightPathSpell(MagicConfig config, String spellName) {
        super(config, spellName);
    }

    @Override
    public void initialize() {
        super.initialize();
        this.flightHandler = new FlightHandler();
    }

    @Override
    public void turnOff() {
        if (this.flightHandler == null) {
            return;
        }
        this.flightHandler.turnOff();
        this.flightHandler = null;
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity livingEntity, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && livingEntity instanceof Player) {
            ActiveFlight flight = new ActiveFlight((Player)livingEntity, this);
            this.flightHandler.addFlight(flight);
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    private static enum FlightState {
        TAKE_OFF,
        CRUISING,
        LANDING,
        DONE;

    }

    private class ActiveFlight {
        private Player player;
        private Entity mountActive;
        private Entity entityToPush;
        private FlightState state;
        private Location lastLocation;
        private FlightPathSpell spell;
        private final boolean wasFlying;
        private final boolean wasFlyingAllowed;
        private int sameLocCount = 0;

        private ActiveFlight(Player caster, FlightPathSpell flightPathSpell2) {
            this.player = caster;
            this.spell = flightPathSpell2;
            this.state = FlightState.TAKE_OFF;
            this.wasFlying = caster.isFlying();
            this.wasFlyingAllowed = caster.getAllowFlight();
            this.lastLocation = caster.getLocation();
        }

        private void start() {
            this.player.setAllowFlight(true);
            this.spell.playSpellEffects(EffectPosition.CASTER, (Entity)this.player);
            this.entityToPush = this.player;
        }

        private void fly() {
            if (this.state == FlightState.DONE) {
                return;
            }
            if (this.player.getLocation().distanceSquared(this.lastLocation) < 0.4) {
                ++this.sameLocCount;
            }
            if (this.sameLocCount > 12) {
                MagicSpells.error("Flight stuck '" + this.spell.getInternalName() + "' at " + this.player.getLocation());
                this.cancel();
                return;
            }
            this.lastLocation = this.player.getLocation();
            if (this.state == FlightState.TAKE_OFF) {
                this.player.setFlying(false);
                double y = this.entityToPush.getLocation().getY();
                if (y >= (double)this.spell.cruisingAltitude) {
                    this.entityToPush.setVelocity(new Vector(0, 0, 0));
                    this.state = FlightState.CRUISING;
                } else {
                    this.entityToPush.setVelocity(new Vector(0, 2, 0));
                }
            } else if (this.state == FlightState.CRUISING) {
                this.player.setFlying(true);
                double x = this.entityToPush.getLocation().getX();
                double z = this.entityToPush.getLocation().getZ();
                if ((double)(this.spell.targetX - 1.0f) <= x && x <= (double)(this.spell.targetX + 1.0f) && (double)(this.spell.targetZ - 1.0f) <= z && z <= (double)(this.spell.targetZ + 1.0f)) {
                    this.entityToPush.setVelocity(new Vector(0, 0, 0));
                    this.state = FlightState.LANDING;
                } else {
                    Vector t = new Vector(this.spell.targetX, (float)this.spell.cruisingAltitude, this.spell.targetZ);
                    Vector v = t.subtract(this.entityToPush.getLocation().toVector());
                    double len = v.lengthSquared();
                    v.normalize().multiply(len > 25.0 ? (double)this.spell.speed : 0.3);
                    this.entityToPush.setVelocity(v);
                }
            } else if (this.state == FlightState.LANDING) {
                this.player.setFlying(false);
                Location l = this.entityToPush.getLocation();
                if (!(BlockUtils.isAir(l.getBlock().getType()) && BlockUtils.isAir(l.subtract(0.0, 1.0, 0.0).getBlock().getType()) && BlockUtils.isAir(l.subtract(0.0, 2.0, 0.0).getBlock().getType()))) {
                    this.player.setFallDistance(0.0f);
                    this.cancel();
                    return;
                }
                this.entityToPush.setVelocity(new Vector(0, -1, 0));
                this.player.setFallDistance(0.0f);
            }
            FlightPathSpell.this.playSpellEffects(EffectPosition.SPECIAL, (Entity)this.player);
        }

        private void cancel() {
            if (this.state != FlightState.DONE) {
                this.state = FlightState.DONE;
                this.player.setFlying(this.wasFlying);
                this.player.setAllowFlight(this.wasFlyingAllowed);
                if (this.mountActive != null) {
                    this.mountActive.eject();
                    this.mountActive.remove();
                }
                FlightPathSpell.this.playSpellEffects(EffectPosition.DELAYED, (Entity)this.player);
                this.player = null;
                this.mountActive = null;
                this.entityToPush = null;
                this.spell = null;
            }
        }

        private boolean isDone() {
            return this.state == FlightState.DONE;
        }
    }

    private class FlightHandler
    implements Runnable,
    Listener {
        private final Map<UUID, ActiveFlight> flights = new HashMap<UUID, ActiveFlight>();
        private boolean inited = false;
        private int task = -1;

        private FlightHandler() {
            this.init();
        }

        private void addFlight(ActiveFlight flight) {
            this.flights.put(flight.player.getUniqueId(), flight);
            flight.start();
            if (this.task < 0) {
                this.task = MagicSpells.scheduleRepeatingTask(this, 0, FlightPathSpell.this.interval);
            }
        }

        private void init() {
            if (this.inited) {
                return;
            }
            this.inited = true;
            MagicSpells.registerEvents(this);
        }

        private void cancel(Player player) {
            ActiveFlight flight = this.flights.remove(player.getUniqueId());
            if (flight != null) {
                flight.cancel();
            }
        }

        private void turnOff() {
            for (ActiveFlight flight : this.flights.values()) {
                flight.cancel();
            }
            MagicSpells.cancelTask(this.task);
            this.flights.clear();
        }

        @EventHandler
        private void onTeleport(PlayerTeleportEvent event) {
            this.cancel(event.getPlayer());
        }

        @EventHandler
        private void onPlayerDeath(PlayerDeathEvent event) {
            this.cancel(event.getEntity());
        }

        @EventHandler
        private void onQuit(PlayerQuitEvent event) {
            this.cancel(event.getPlayer());
        }

        @Override
        public void run() {
            Iterator<ActiveFlight> iter = this.flights.values().iterator();
            while (iter.hasNext()) {
                ActiveFlight flight = iter.next();
                if (flight.isDone()) {
                    iter.remove();
                    continue;
                }
                flight.fly();
            }
            if (this.flights.isEmpty()) {
                MagicSpells.cancelTask(this.task);
                this.task = -1;
            }
        }
    }
}

