/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.Action
 *  org.bukkit.event.player.PlayerInteractEvent
 *  org.bukkit.event.player.PlayerToggleFlightEvent
 *  org.bukkit.event.player.PlayerToggleSneakEvent
 */
package com.nisovin.magicspells.listeners;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.util.CastItem;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerToggleFlightEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public class DanceCastListener
implements Listener {
    private static final Pattern DANCE_CAST_PATTERN = Pattern.compile("[CSUJLRFBA]+");
    private final MagicSpells plugin;
    private CastItem danceCastWand;
    private final int duration;
    private final Map<String, Spell> spells = new HashMap<String, Spell>();
    private final Map<String, String> playerCasts = new HashMap<String, String>();
    private final Map<String, Integer> playerTasks = new HashMap<String, Integer>();
    private final Map<String, Location> playerLocations = new HashMap<String, Location>();
    private boolean dynamicCasting = false;
    private boolean enableMovement = false;
    private boolean enableDoubleJump = false;
    private String startSound = null;
    private float startSoundVolume = 1.0f;
    private float startSoundPitch = 1.0f;
    private final String strDanceFail;
    private final String strDanceStart;
    private final String strDanceComplete;

    public DanceCastListener(MagicSpells plugin, MagicConfig config) {
        this.plugin = plugin;
        String path = "general.";
        MagicItem magicItem = MagicItems.getMagicItemFromString(config.getString(path + "dance-cast-item", "MUSIC_DISC_13"));
        if (magicItem != null) {
            this.danceCastWand = new CastItem(magicItem.getItemStack());
        }
        this.duration = config.getInt(path + "dance-cast-duration", 200);
        this.dynamicCasting = config.getBoolean(path + "dance-cast-dynamic", false);
        this.startSound = config.getString(path + "dance-cast-start-sound", null);
        if (this.startSound != null && this.startSound.contains(",")) {
            String[] split = this.startSound.split(",");
            this.startSound = split[0];
            this.startSoundVolume = Float.parseFloat(split[1]);
            if (split.length > 2) {
                this.startSoundPitch = Float.parseFloat(split[2]);
            }
        }
        this.strDanceFail = config.getString(path + "str-dance-fail", "Your dancing has no effect.");
        this.strDanceStart = config.getString(path + "str-dance-start", "You begin to cast a spell.");
        this.strDanceComplete = config.getString(path + "str-dance-complete", "");
        for (Spell spell : MagicSpells.spells()) {
            String seq = spell.getDanceCastSequence();
            if (seq == null || !RegexUtil.matches(DANCE_CAST_PATTERN, seq)) continue;
            this.spells.put(seq, spell);
            if (seq.contains("D")) {
                this.enableDoubleJump = true;
            }
            if (seq.contains("F") || seq.contains("B") || seq.contains("L") || seq.contains("R") || seq.contains("J")) {
                this.enableMovement = true;
            }
            MagicSpells.debug("Dance cast registered: " + spell.getInternalName() + " - " + seq);
        }
        if (!this.spells.isEmpty()) {
            MagicSpells.registerEvents(this);
        }
    }

    private boolean processDanceCast(Player player, String castSequence, boolean forceEnd) {
        boolean casted = false;
        Spell spell = this.spells.get(castSequence);
        if (spell != null) {
            MagicSpells.sendMessage(this.strDanceComplete, (LivingEntity)player, MagicSpells.NULL_ARGS);
            Spell.SpellCastResult result = spell.cast((LivingEntity)player);
            casted = result.state == Spell.SpellCastState.NORMAL && result.action != Spell.PostCastAction.ALREADY_HANDLED;
        } else if (forceEnd) {
            MagicSpells.sendMessage(this.strDanceFail, (LivingEntity)player, MagicSpells.NULL_ARGS);
        }
        if (casted || forceEnd) {
            String playerName = player.getName();
            if (this.enableDoubleJump) {
                player.setFlying(false);
                player.setAllowFlight(false);
            }
            this.playerLocations.remove(playerName);
            Integer taskId = this.playerTasks.remove(playerName);
            if (taskId != null) {
                MagicSpells.cancelTask(taskId);
            }
            this.playerCasts.remove(playerName);
        }
        return casted;
    }

    @EventHandler
    public void onInteract(PlayerInteractEvent event) {
        if (!event.hasItem()) {
            return;
        }
        if (this.danceCastWand == null) {
            return;
        }
        if (!this.danceCastWand.equals(event.getItem())) {
            return;
        }
        Action action = event.getAction();
        Player player = event.getPlayer();
        String playerName = player.getName();
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            String castSequence = this.playerCasts.remove(playerName);
            if (castSequence != null) {
                castSequence = this.processMovement(player, castSequence);
                MagicSpells.debug("Player " + player.getName() + " performed dance sequence " + castSequence);
                this.processDanceCast(player, castSequence, true);
                return;
            }
            if (!player.isSneaking() && !player.isFlying()) {
                this.playerCasts.put(playerName, "");
                this.playerLocations.put(playerName, player.getLocation());
                if (this.enableDoubleJump) {
                    player.setAllowFlight(true);
                    player.setFlying(false);
                }
                MagicSpells.sendMessage(this.strDanceStart, (LivingEntity)player, MagicSpells.NULL_ARGS);
                if (this.startSound != null) {
                    player.playSound(player.getLocation(), this.startSound, this.startSoundVolume, this.startSoundPitch);
                }
                if (this.duration > 0) {
                    this.playerTasks.put(playerName, MagicSpells.scheduleDelayedTask(new DanceCastDuration(playerName), this.duration));
                }
            }
            return;
        }
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            String castSequence = this.playerCasts.get(playerName);
            if (castSequence == null) {
                return;
            }
            castSequence = this.processMovement(player, castSequence) + 'C';
            this.playerCasts.put(playerName, castSequence);
            if (this.dynamicCasting) {
                this.processDanceCast(player, castSequence, false);
            }
        }
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        Player player = event.getPlayer();
        String playerName = player.getName();
        String castSequence = this.playerCasts.get(playerName);
        if (castSequence == null) {
            return;
        }
        castSequence = this.processMovement(player, castSequence) + (event.isSneaking() ? "S" : "U");
        this.playerCasts.put(playerName, castSequence);
        if (this.dynamicCasting) {
            this.processDanceCast(player, castSequence, false);
        }
    }

    @EventHandler
    public void onFly(PlayerToggleFlightEvent event) {
        if (!this.enableDoubleJump) {
            return;
        }
        Player player = event.getPlayer();
        String playerName = player.getName();
        String castSequence = this.playerCasts.get(playerName);
        if (castSequence != null && event.isFlying()) {
            event.setCancelled(true);
            castSequence = this.processMovement(player, castSequence);
            this.playerCasts.put(playerName, castSequence + 'D');
        }
    }

    private String processMovement(Player player, String castSequence) {
        float diff;
        float dir;
        if (!this.enableMovement) {
            return castSequence;
        }
        Location firstLoc = this.playerLocations.get(player.getName());
        this.playerLocations.put(player.getName(), player.getLocation());
        if (firstLoc == null || firstLoc.distanceSquared(player.getLocation()) < (double)0.04f) {
            return castSequence;
        }
        float facing = firstLoc.getYaw();
        if (facing < 0.0f) {
            facing += 360.0f;
        }
        if ((dir = (float)Util.getYawOfVector(player.getLocation().toVector().subtract(firstLoc.toVector()))) < 0.0f) {
            dir += 360.0f;
        }
        if ((diff = facing - dir) < 0.0f) {
            diff += 360.0f;
        }
        if (diff < 20.0f || diff > 340.0f) {
            castSequence = castSequence + "F";
        } else if (70.0f < diff && diff < 110.0f) {
            castSequence = castSequence + "L";
        } else if (160.0f < diff && diff < 200.0f) {
            castSequence = castSequence + "B";
        } else if (250.0f < diff && diff < 290.0f) {
            castSequence = castSequence + "R";
        }
        if (player.getLocation().getY() - firstLoc.getY() > 0.4) {
            castSequence = castSequence + "J";
        }
        return castSequence;
    }

    private class DanceCastDuration
    implements Runnable {
        private final String playerName;

        DanceCastDuration(String playerName) {
            this.playerName = playerName;
        }

        @Override
        public void run() {
            String cast = (String)DanceCastListener.this.playerCasts.remove(this.playerName);
            DanceCastListener.this.playerLocations.remove(this.playerName);
            DanceCastListener.this.playerTasks.remove(this.playerName);
            if (cast == null) {
                return;
            }
            Player player = PlayerNameUtils.getPlayerExact(this.playerName);
            if (player != null) {
                MagicSpells.sendMessage(DanceCastListener.this.strDanceFail, (LivingEntity)player, MagicSpells.NULL_ARGS);
            }
        }
    }
}

