/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.block.Sign
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 */
package com.nisovin.magicspells.spells.targeted;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.spells.TargetedEntityFromLocationSpell;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.PlayerNameUtils;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;

public class SummonSpell
extends TargetedSpell
implements TargetedEntitySpell,
TargetedEntityFromLocationSpell {
    private Map<Player, Location> pendingSummons;
    private Map<Player, Long> pendingTimes;
    private final int maxAcceptDelay = this.getConfigInt("max-accept-delay", 90);
    private final boolean requireExactName = this.getConfigBoolean("require-exact-name", false);
    private final boolean requireAcceptance = this.getConfigBoolean("require-acceptance", true);
    private final String strUsage = this.getConfigString("str-usage", "Usage: /cast summon <playername>, or /cast summon \nwhile looking at a sign with a player name on the first line.");
    private final String acceptCommand = this.getConfigString("accept-command", "accept");
    private final String strSummonPending = this.getConfigString("str-summon-pending", "You are being summoned! Type /accept to teleport.");
    private final String strSummonExpired = this.getConfigString("str-summon-expired", "The summon has expired.");
    private final String strSummonAccepted = this.getConfigString("str-summon-accepted", "You have been summoned.");

    public SummonSpell(MagicConfig config, String spellName) {
        super(config, spellName);
        if (this.requireAcceptance) {
            this.pendingSummons = new HashMap<Player, Location>();
            this.pendingTimes = new HashMap<Player, Long>();
        }
    }

    @Override
    public Spell.PostCastAction castSpell(LivingEntity caster, Spell.SpellCastState state, float power, String[] args2) {
        if (state == Spell.SpellCastState.NORMAL && caster instanceof Player) {
            String targetName = "";
            Location landLoc = null;
            if (args2 != null && args2.length > 0) {
                targetName = args2[0];
                landLoc = caster.getLocation().add(0.0, 0.25, 0.0);
            } else {
                Block block = this.getTargetedBlock(caster, 10.0f);
                if (block != null && block.getType().name().contains("SIGN")) {
                    Sign sign = (Sign)block.getState();
                    targetName = sign.getLine(0);
                    landLoc = block.getLocation().add(0.5, 0.25, 0.5);
                }
            }
            if (targetName.isEmpty()) {
                this.sendMessage(this.strUsage, caster, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            if (landLoc == null || !BlockUtils.isSafeToStand(landLoc.clone())) {
                this.sendMessage(this.strUsage, caster, args2);
                return Spell.PostCastAction.ALREADY_HANDLED;
            }
            Player target = null;
            if (this.requireExactName) {
                target = PlayerNameUtils.getPlayer(targetName);
                if (target != null && !target.getName().equalsIgnoreCase(targetName)) {
                    target = null;
                }
            } else {
                List players = Bukkit.getServer().matchPlayer(targetName);
                if (players != null && players.size() == 1) {
                    target = (Player)players.get(0);
                }
            }
            if (target == null) {
                return this.noTarget(caster);
            }
            if (this.requireAcceptance) {
                this.pendingSummons.put(target, landLoc);
                this.pendingTimes.put(target, System.currentTimeMillis());
                this.sendMessage(this.strSummonPending, (LivingEntity)target, args2, "%a", ((Player)caster).getDisplayName());
            } else {
                target.teleport(landLoc);
                this.sendMessage(this.strSummonAccepted, (LivingEntity)target, args2, "%a", ((Player)caster).getDisplayName());
            }
            this.sendMessages(caster, (LivingEntity)target, args2);
            return Spell.PostCastAction.NO_MESSAGES;
        }
        return Spell.PostCastAction.HANDLE_NORMALLY;
    }

    @Override
    public boolean castAtEntity(LivingEntity caster, LivingEntity target, float power) {
        return target.teleport((Entity)caster);
    }

    @Override
    public boolean castAtEntity(LivingEntity target, float power) {
        return false;
    }

    @Override
    public boolean castAtEntityFromLocation(LivingEntity caster, Location from, LivingEntity target, float power) {
        return target.teleport(from);
    }

    @Override
    public boolean castAtEntityFromLocation(Location from, LivingEntity target, float power) {
        return target.teleport(from);
    }

    @EventHandler(priority=EventPriority.LOW)
    public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
        if (!this.requireAcceptance) {
            return;
        }
        if (!event.getMessage().equalsIgnoreCase('/' + this.acceptCommand)) {
            return;
        }
        if (!this.pendingSummons.containsKey(event.getPlayer())) {
            return;
        }
        Player player = event.getPlayer();
        if (this.maxAcceptDelay > 0 && this.pendingTimes.get(player) + (long)this.maxAcceptDelay * 1000L < System.currentTimeMillis()) {
            this.sendMessage(this.strSummonExpired, (LivingEntity)player, MagicSpells.NULL_ARGS);
        } else {
            player.teleport(this.pendingSummons.get(player));
            this.sendMessage(this.strSummonAccepted, (LivingEntity)player, MagicSpells.NULL_ARGS);
        }
        this.pendingSummons.remove(player);
        this.pendingTimes.remove(player);
        event.setCancelled(true);
    }

    @Override
    public List<String> tabComplete(CommandSender sender, String partial) {
        if (partial.contains(" ")) {
            return null;
        }
        return this.tabCompletePlayerName(sender, partial);
    }
}

