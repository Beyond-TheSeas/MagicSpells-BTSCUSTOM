/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.OfflinePlayer
 *  org.bukkit.World
 *  org.bukkit.command.BlockCommandSender
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.PlayerInventory
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.ACFBukkitUtil;
import com.nisovin.magicspells.shaded.acf.ACFPatterns;
import com.nisovin.magicspells.shaded.acf.ACFUtil;
import com.nisovin.magicspells.shaded.acf.BukkitCommandContexts_1_12;
import com.nisovin.magicspells.shaded.acf.BukkitCommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.BukkitCommandIssuer;
import com.nisovin.magicspells.shaded.acf.BukkitCommandManager;
import com.nisovin.magicspells.shaded.acf.CommandContexts;
import com.nisovin.magicspells.shaded.acf.InvalidCommandArgument;
import com.nisovin.magicspells.shaded.acf.MessageKeys;
import com.nisovin.magicspells.shaded.acf.MinecraftMessageKeys;
import com.nisovin.magicspells.shaded.acf.contexts.OnlinePlayer;
import com.nisovin.magicspells.shaded.locales.MessageKeyProvider;
import java.util.HashSet;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.OfflinePlayer;
import org.bukkit.World;
import org.bukkit.command.BlockCommandSender;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.PlayerInventory;
import org.jetbrains.annotations.Nullable;

public class BukkitCommandContexts
extends CommandContexts<BukkitCommandExecutionContext> {
    public BukkitCommandContexts(BukkitCommandManager manager) {
        super(manager);
        this.registerContext(com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer.class, c -> this.getOnlinePlayer((BukkitCommandIssuer)c.getIssuer(), c.popFirstArg(), c.isOptional()));
        this.registerContext(OnlinePlayer.class, c -> {
            com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer onlinePlayer = this.getOnlinePlayer((BukkitCommandIssuer)c.getIssuer(), c.popFirstArg(), c.isOptional());
            return onlinePlayer != null ? new OnlinePlayer(onlinePlayer.getPlayer()) : null;
        });
        this.registerContext(com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer[].class, c -> {
            BukkitCommandIssuer issuer = (BukkitCommandIssuer)c.getIssuer();
            String search = c.popFirstArg();
            boolean allowMissing = c.hasFlag("allowmissing");
            HashSet<com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer> players = new HashSet<com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer>();
            Pattern split = ACFPatterns.COMMA;
            String splitter = c.getFlagValue("splitter", (String)null);
            if (splitter != null) {
                split = Pattern.compile(Pattern.quote(splitter));
            }
            for (String lookup : split.split(search)) {
                com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer player = this.getOnlinePlayer(issuer, lookup, allowMissing);
                if (player == null) continue;
                players.add(player);
            }
            if (players.isEmpty() && !c.hasFlag("allowempty")) {
                issuer.sendError(MinecraftMessageKeys.NO_PLAYER_FOUND_SERVER, "{search}", search);
                throw new InvalidCommandArgument(false);
            }
            return players.toArray(new com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer[players.size()]);
        });
        this.registerIssuerAwareContext(World.class, c -> {
            World world;
            String firstArg = c.getFirstArg();
            World world2 = world = firstArg != null ? Bukkit.getWorld((String)firstArg) : null;
            if (world != null) {
                c.popFirstArg();
            }
            if (world == null && c.getSender() instanceof Player) {
                world = ((Entity)c.getSender()).getWorld();
            }
            if (world == null) {
                throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.INVALID_WORLD, new String[0]);
            }
            return world;
        });
        this.registerIssuerAwareContext(CommandSender.class, BukkitCommandExecutionContext::getSender);
        this.registerIssuerAwareContext(Player.class, c -> {
            boolean isOptional = c.isOptional();
            CommandSender sender = c.getSender();
            boolean isPlayerSender = sender instanceof Player;
            if (!c.hasFlag("other")) {
                PlayerInventory inventory;
                Player player;
                Player player2 = player = isPlayerSender ? (Player)sender : null;
                if (player == null && !isOptional) {
                    throw new InvalidCommandArgument((MessageKeyProvider)MessageKeys.NOT_ALLOWED_ON_CONSOLE, false, new String[0]);
                }
                PlayerInventory playerInventory = inventory = player != null ? player.getInventory() : null;
                if (inventory != null && c.hasFlag("itemheld") && !ACFBukkitUtil.isValidItem(inventory.getItem(inventory.getHeldItemSlot()))) {
                    throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.YOU_MUST_BE_HOLDING_ITEM, false, new String[0]);
                }
                return player;
            }
            String arg = c.popFirstArg();
            if (arg == null && isOptional) {
                if (c.hasFlag("defaultself")) {
                    if (isPlayerSender) {
                        return (Player)sender;
                    }
                    throw new InvalidCommandArgument((MessageKeyProvider)MessageKeys.NOT_ALLOWED_ON_CONSOLE, false, new String[0]);
                }
                return null;
            }
            if (arg == null) {
                throw new InvalidCommandArgument();
            }
            com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer onlinePlayer = this.getOnlinePlayer((BukkitCommandIssuer)c.getIssuer(), arg, isOptional);
            return onlinePlayer != null ? onlinePlayer.getPlayer() : null;
        });
        this.registerContext(OfflinePlayer.class, c -> {
            OfflinePlayer offlinePlayer;
            String name = c.popFirstArg();
            if (c.hasFlag("uuid")) {
                UUID uuid;
                try {
                    uuid = UUID.fromString(name);
                }
                catch (IllegalArgumentException e) {
                    throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.NO_PLAYER_FOUND_OFFLINE, "{search}", name);
                }
                offlinePlayer = Bukkit.getOfflinePlayer((UUID)uuid);
            } else {
                if (!ACFBukkitUtil.isValidName(name)) {
                    throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.IS_NOT_A_VALID_NAME, "{name}", name);
                }
                offlinePlayer = Bukkit.getOfflinePlayer((String)name);
            }
            if (offlinePlayer == null || !offlinePlayer.hasPlayedBefore() && !offlinePlayer.isOnline()) {
                throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.NO_PLAYER_FOUND_OFFLINE, "{search}", name);
            }
            return offlinePlayer;
        });
        this.registerContext(ChatColor.class, c -> {
            ChatColor match;
            String filter;
            String first = c.popFirstArg();
            Stream<ChatColor> colors = Stream.of(ChatColor.values());
            if (c.hasFlag("colorsonly")) {
                colors = colors.filter(color -> color.ordinal() <= 15);
            }
            if ((filter = c.getFlagValue("filter", (String)null)) != null) {
                String finalFilter = filter = ACFUtil.simplifyString(filter);
                colors = colors.filter(color -> finalFilter.equals(ACFUtil.simplifyString(color.name())));
            }
            if ((match = (ChatColor)ACFUtil.simpleMatch(ChatColor.class, first)) == null) {
                String valid = colors.map(color -> "<c2>" + ACFUtil.simplifyString(color.name()) + "</c2>").collect(Collectors.joining("<c1>,</c1> "));
                throw new InvalidCommandArgument((MessageKeyProvider)MessageKeys.PLEASE_SPECIFY_ONE_OF, "{valid}", valid);
            }
            return match;
        });
        this.registerContext(Location.class, c -> {
            String rest;
            String world;
            String input = c.popFirstArg();
            CommandSender sender = c.getSender();
            String[] split = ACFPatterns.COLON.split(input, 2);
            if (split.length == 0) {
                throw new InvalidCommandArgument(true);
            }
            if (split.length < 2 && !(sender instanceof Player) && !(sender instanceof BlockCommandSender)) {
                throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.LOCATION_PLEASE_SPECIFY_WORLD, new String[0]);
            }
            Location sourceLoc = null;
            if (split.length == 2) {
                world = split[0];
                rest = split[1];
            } else if (sender instanceof Player) {
                sourceLoc = ((Player)sender).getLocation();
                world = sourceLoc.getWorld().getName();
                rest = split[0];
            } else if (sender instanceof BlockCommandSender) {
                sourceLoc = ((BlockCommandSender)sender).getBlock().getLocation();
                world = sourceLoc.getWorld().getName();
                rest = split[0];
            } else {
                throw new InvalidCommandArgument(true);
            }
            boolean rel = rest.startsWith("~");
            split = ACFPatterns.COMMA.split(rel ? rest.substring(1) : rest);
            if (split.length < 3) {
                throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.LOCATION_PLEASE_SPECIFY_XYZ, new String[0]);
            }
            Double x = ACFUtil.parseDouble(split[0]);
            Double y = ACFUtil.parseDouble(split[1]);
            Double z = ACFUtil.parseDouble(split[2]);
            if (sourceLoc != null && rel) {
                x = x + sourceLoc.getX();
                y = y + sourceLoc.getY();
                z = z + sourceLoc.getZ();
            } else if (rel) {
                throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.LOCATION_CONSOLE_NOT_RELATIVE, new String[0]);
            }
            if (x == null || y == null || z == null) {
                throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.LOCATION_PLEASE_SPECIFY_XYZ, new String[0]);
            }
            World worldObj = Bukkit.getWorld((String)world);
            if (worldObj == null) {
                throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.INVALID_WORLD, new String[0]);
            }
            if (split.length >= 5) {
                Float yaw = ACFUtil.parseFloat(split[3]);
                Float pitch = ACFUtil.parseFloat(split[4]);
                if (pitch == null || yaw == null) {
                    throw new InvalidCommandArgument((MessageKeyProvider)MinecraftMessageKeys.LOCATION_PLEASE_SPECIFY_XYZ, new String[0]);
                }
                return new Location(worldObj, x.doubleValue(), y.doubleValue(), z.doubleValue(), yaw.floatValue(), pitch.floatValue());
            }
            return new Location(worldObj, x.doubleValue(), y.doubleValue(), z.doubleValue());
        });
        if (manager.mcMinorVersion >= 12) {
            BukkitCommandContexts_1_12.register(this);
        }
    }

    @Nullable
    com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer getOnlinePlayer(BukkitCommandIssuer issuer, String lookup, boolean allowMissing) throws InvalidCommandArgument {
        Player player = ACFBukkitUtil.findPlayerSmart(issuer, lookup);
        if (player == null) {
            if (allowMissing) {
                return null;
            }
            throw new InvalidCommandArgument(false);
        }
        return new com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer(player);
    }
}

