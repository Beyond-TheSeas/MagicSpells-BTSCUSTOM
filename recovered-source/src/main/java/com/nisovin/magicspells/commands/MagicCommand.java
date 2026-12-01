/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.World
 *  org.bukkit.block.Block
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.ConsoleCommandSender
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.permissions.Permissible
 */
package com.nisovin.magicspells.commands;

import catt.snoop.magicspell112.mana.ManaChangeReason;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Perm;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.commands.CommandHelpFilter;
import com.nisovin.magicspells.commands.HelpPermission;
import com.nisovin.magicspells.handlers.MagicXpHandler;
import com.nisovin.magicspells.shaded.acf.ACFBukkitUtil;
import com.nisovin.magicspells.shaded.acf.ACFUtil;
import com.nisovin.magicspells.shaded.acf.BaseCommand;
import com.nisovin.magicspells.shaded.acf.CommandHelp;
import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import com.nisovin.magicspells.shaded.acf.ConditionFailedException;
import com.nisovin.magicspells.shaded.acf.InvalidCommandArgument;
import com.nisovin.magicspells.shaded.acf.PaperCommandManager;
import com.nisovin.magicspells.shaded.acf.annotation.CommandAlias;
import com.nisovin.magicspells.shaded.acf.annotation.CommandCompletion;
import com.nisovin.magicspells.shaded.acf.annotation.Conditions;
import com.nisovin.magicspells.shaded.acf.annotation.Description;
import com.nisovin.magicspells.shaded.acf.annotation.HelpCommand;
import com.nisovin.magicspells.shaded.acf.annotation.Optional;
import com.nisovin.magicspells.shaded.acf.annotation.Subcommand;
import com.nisovin.magicspells.shaded.acf.annotation.Syntax;
import com.nisovin.magicspells.shaded.acf.bukkit.contexts.OnlinePlayer;
import com.nisovin.magicspells.spells.TargetedEntitySpell;
import com.nisovin.magicspells.spells.TargetedLocationSpell;
import com.nisovin.magicspells.util.RegexUtil;
import com.nisovin.magicspells.util.TxtUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.VariableMod;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.nisovin.magicspells.variables.Variable;
import java.io.File;
import java.io.FileWriter;
import java.io.Writer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.Permissible;

@CommandAlias(value="ms|magicspells")
public class MagicCommand
extends BaseCommand {
    private static final File PLUGIN_FOLDER = MagicSpells.getInstance().getDataFolder();
    private static final Pattern QUOTATIONS_PATTERN = Pattern.compile("^[\"']|[\"']$");

    public MagicCommand() {
        PaperCommandManager commandManager = MagicSpells.getCommandManager();
        commandManager.getCommandConditions().addCondition("mana_is_enabled", context -> {
            if (!MagicSpells.isManaSystemEnabled()) {
                throw new ConditionFailedException("The Mana system is not enabled.");
            }
        });
        commandManager.getCommandCompletions().registerAsyncCompletion("spells", context -> {
            HashSet<String> spells = new HashSet<String>();
            if (context.getConfig() != null && context.getConfig().equals("*")) {
                spells.add("*");
            }
            spells.addAll(MagicCommand.getSpellNames(MagicSpells.spells()));
            return spells;
        });
        commandManager.getCommandCompletions().registerAsyncCompletion("owned_spells", context -> {
            Player player = context.getPlayer();
            if (player == null) {
                return Collections.emptyList();
            }
            return MagicCommand.getSpellNames(MagicSpells.getSpellbook(player).getSpells());
        });
        commandManager.getCommandCompletions().registerAsyncCompletion("players+", context -> {
            HashSet<String> players = new HashSet<String>();
            players.add("*");
            for (Player player : Bukkit.getOnlinePlayers()) {
                players.add(player.getName());
            }
            return players;
        });
        commandManager.getCommandCompletions().registerAsyncCompletion("variables", context -> MagicSpells.getVariableManager().getVariables().keySet());
        commandManager.getCommandCompletions().registerAsyncCompletion("magic_items", context -> MagicItems.getMagicItemKeys());
        commandManager.getCommandCompletions().registerAsyncCompletion("looking_at", context -> {
            HashSet<String> completions = new HashSet<String>();
            if (!context.getIssuer().isPlayer()) {
                return completions;
            }
            String config = context.getConfig();
            if (config == null || config.isEmpty()) {
                return completions;
            }
            Player player = context.getPlayer();
            Block block = player.getTargetBlock(null, 6);
            if (block == null) {
                return null;
            }
            if (block.getType().equals((Object)Material.AIR)) {
                return completions;
            }
            Location location = block.getLocation();
            String num = "";
            switch (config.toLowerCase()) {
                case "x": {
                    num = num + location.getX();
                    break;
                }
                case "y": {
                    num = num + location.getY();
                    break;
                }
                case "z": {
                    num = num + location.getZ();
                    break;
                }
                case "pitch": {
                    num = num + player.getLocation().getPitch();
                    break;
                }
                case "yaw": {
                    num = num + player.getLocation().getYaw();
                }
            }
            if (!num.isEmpty()) {
                completions.add(num);
            }
            return completions;
        });
        commandManager.getCommandCompletions().registerAsyncCompletion("power", context -> {
            Player player = context.getPlayer();
            if (player == null) {
                return Collections.emptyList();
            }
            if (!Perm.COMMAND_CAST_POWER.has((Permissible)player)) {
                return Collections.emptyList();
            }
            return Collections.singleton("-p:");
        });
    }

    private static Set<String> getSpellNames(Collection<Spell> spells) {
        HashSet<String> spellNames = new HashSet<String>();
        for (Spell spell : spells) {
            String[] aliases;
            String name;
            if (spell.canCastByCommand()) continue;
            boolean added = false;
            if (MagicSpells.tabCompleteInternalNames()) {
                spellNames.add(spell.getInternalName());
                added = true;
            }
            if ((name = spell.getName()) != null && !name.equals(spell.getInternalName())) {
                spellNames.add("\"" + Util.decolorize(name) + "\"");
                added = true;
            }
            if (!added) {
                spellNames.add(spell.getInternalName());
            }
            if ((aliases = spell.getAliases()) == null || aliases.length <= 0) continue;
            Collections.addAll(spellNames, aliases);
        }
        return spellNames;
    }

    private static Spell getSpell(CommandIssuer issuer, String name) {
        Spell spell = MagicSpells.getSpellByInternalName(name);
        if (spell == null) {
            name = RegexUtil.replaceAll(QUOTATIONS_PATTERN, name, "");
            spell = MagicSpells.getSpellByInGameName(name);
        }
        if (spell == null) {
            issuer.sendMessage(MagicSpells.getTextColor() + "No matching spell found: '" + name + "'");
        }
        return spell;
    }

    private static Player getPlayerFromIssuer(CommandIssuer issuer) {
        if (issuer.isPlayer()) {
            return (Player)issuer.getIssuer();
        }
        issuer.sendMessage(MagicSpells.getTextColor() + "You must be a player in order to perform this command.");
        return null;
    }

    private static LivingEntity getEntity(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }
        UUID uuid = null;
        try {
            uuid = UUID.fromString(input);
        }
        catch (IllegalArgumentException illegalArgumentException) {
            // empty catch block
        }
        if (uuid != null) {
            Entity entity = Bukkit.getEntity((UUID)uuid);
            return entity instanceof LivingEntity ? (LivingEntity)entity : null;
        }
        Player player = Bukkit.getPlayer((String)input);
        return player != null && player.isOnline() ? player : null;
    }

    private static String[] getCustomArgs(String[] args2, int lastParameter) {
        if (args2.length <= lastParameter) {
            return null;
        }
        ArrayList<String> spellArgs = new ArrayList<String>();
        for (String string : Arrays.copyOfRange(args2, lastParameter, args2.length)) {
            if (string.startsWith("-p:")) continue;
            spellArgs.add(string);
        }
        return spellArgs.toArray(new String[0]);
    }

    private static boolean hasPowerArg(String[] args2) {
        for (String string : args2) {
            if (!string.startsWith("-p:")) continue;
            return true;
        }
        return false;
    }

    private static float getPowerFromArgs(String[] args2) {
        float power = 1.0f;
        for (String string : args2) {
            if (!string.startsWith("-p:")) continue;
            power = ACFUtil.parseFloat(string.substring(3), Float.valueOf(1.0f)).floatValue();
            break;
        }
        return power;
    }

    private static boolean noPermission(CommandSender sender, Perm perm) {
        return MagicCommand.noPermission(sender, perm, "You do not have permission to perform this command.");
    }

    private static boolean noPermission(CommandSender sender, Perm perm, String error) {
        if (perm.has((Permissible)sender)) {
            return false;
        }
        sender.sendMessage(Util.colorize("&4Error: " + error));
        return true;
    }

    @HelpCommand
    @Syntax(value="[command]")
    @Description(value="Display command help.")
    public void doHelp(CommandSender sender, CommandHelp help) {
        if (MagicCommand.noPermission(sender, Perm.COMMAND_HELP)) {
            return;
        }
        CommandHelpFilter.filter(sender, help);
        help.showHelp();
    }

    @Subcommand(value="reload")
    @CommandCompletion(value="@players @nothing")
    @Syntax(value="[player]")
    @Description(value="Reloads MagicSpells. If player is specified, then it reloads their spellbook.")
    @HelpPermission(permission=Perm.COMMAND_RELOAD)
    public static void onReload(CommandIssuer issuer, String[] args2) {
        if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_RELOAD)) {
            return;
        }
        MagicSpells plugin = MagicSpells.getInstance();
        if (args2.length == 0) {
            plugin.unload();
            plugin.load();
            issuer.sendMessage(MagicSpells.getTextColor() + "MagicSpells plugin reloaded.");
        } else {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_RELOAD_SPELLBOOK)) {
                return;
            }
            Player player = ACFBukkitUtil.findPlayerSmart(issuer, args2[0]);
            if (player == null) {
                return;
            }
            MagicSpells.getSpellbooks().put(player.getName(), new Spellbook(player, plugin));
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " spellbook has been reloaded.");
        }
    }

    @Subcommand(value="reloadeffectlib")
    @Description(value="Reloads EffectLib, the shaded version inside MagicSpells.")
    @HelpPermission(permission=Perm.COMMAND_RELOAD_EFFECTLIB)
    public static void onReloadEffectLib(CommandIssuer issuer) {
        if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_RELOAD_EFFECTLIB)) {
            return;
        }
        MagicSpells.disposeEffectlib();
        MagicSpells.setupEffectlib();
        issuer.sendMessage(MagicSpells.getTextColor() + "Effectlib reloaded.");
    }

    @Subcommand(value="resetcd")
    @CommandCompletion(value="@players+ @spells:* @nothing")
    @Syntax(value="[player/*] [spell/*]")
    @Description(value="Reset cooldown of all players or a player for a spell or all spells.")
    @HelpPermission(permission=Perm.COMMAND_RESET_COOLDOWN)
    public static void onResetCD(CommandIssuer issuer, String[] args2) {
        if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_RESET_COOLDOWN)) {
            return;
        }
        args2 = Util.splitParams(args2);
        Player player = null;
        Spell spell = null;
        if (args2.length > 0 && !args2[0].isEmpty()) {
            if (!args2[0].equals("*") && (player = ACFBukkitUtil.findPlayerSmart(issuer, args2[0])) == null) {
                return;
            }
            if (args2.length > 1 && !args2[1].equals("*") && (spell = MagicCommand.getSpell(issuer, String.join((CharSequence)" ", Arrays.copyOfRange(args2, 1, args2.length)))) == null) {
                return;
            }
        }
        if (player == null && args2[0].isEmpty() && issuer.isPlayer()) {
            player = (Player)issuer.getIssuer();
        }
        HashSet<Spell> spells = new HashSet<Spell>();
        if (spell == null) {
            spells.addAll(MagicSpells.getSpells().values());
        } else {
            spells.add(spell);
        }
        for (Spell s : spells) {
            if (player == null) {
                s.getCooldowns().clear();
                continue;
            }
            s.setCooldown((LivingEntity)player, 0.0f);
        }
        issuer.sendMessage(MagicSpells.getTextColor() + "Cooldowns reset" + (player == null ? "" : " for " + player.getName()) + (spell == null ? "" : " for spell " + Util.colorize(spell.getName())) + ".");
    }

    @Subcommand(value="magicitem")
    @CommandCompletion(value="@magic_items @players @nothing")
    @Syntax(value="<magicItem> [amount] [player]")
    @Description(value="Give a user a Magic Item.")
    @HelpPermission(permission=Perm.COMMAND_MAGIC_ITEM)
    public static void onMagicItem(CommandIssuer issuer, String[] args2) {
        if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MAGIC_ITEM)) {
            return;
        }
        if (args2.length == 0) {
            throw new InvalidCommandArgument();
        }
        MagicItem magicItem = MagicItems.getMagicItemByInternalName(args2[0]);
        if (magicItem == null) {
            throw new ConditionFailedException("No matching Magic Item found: '" + args2[0] + "'");
        }
        int amount = 1;
        Player player = null;
        if (args2.length > 1) {
            if (ACFUtil.isInteger(args2[1])) {
                amount = Integer.parseInt(args2[1]);
            } else {
                player = ACFBukkitUtil.findPlayerSmart(issuer, args2[1]);
                if (player == null) {
                    throw new InvalidCommandArgument();
                }
            }
            if (args2.length > 2 && (player = ACFBukkitUtil.findPlayerSmart(issuer, args2[2])) == null) {
                return;
            }
        }
        if (player == null) {
            player = MagicCommand.getPlayerFromIssuer(issuer);
        }
        if (player == null) {
            return;
        }
        ItemStack item = magicItem.getItemStack();
        item.setAmount(amount);
        player.getInventory().addItem(new ItemStack[]{item});
        issuer.sendMessage(MagicSpells.getTextColor() + player.getName() + " received a magic item (" + args2[0] + " x" + amount + ").");
    }

    @Subcommand(value="profilereport")
    @Description(value="Save profile report to a file.")
    @HelpPermission(permission=Perm.COMMAND_PROFILE_REPORT)
    public static void onProfiler(CommandIssuer issuer) {
        if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_PROFILE_REPORT)) {
            return;
        }
        MagicSpells.profilingReport();
        issuer.sendMessage(MagicSpells.getTextColor() + "Created profiling report.");
    }

    @Subcommand(value="debug")
    @Description(value="Toggle MagicSpells debug mode.")
    @HelpPermission(permission=Perm.COMMAND_DEBUG)
    public static void onDebug(CommandIssuer issuer) {
        if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_DEBUG)) {
            return;
        }
        MagicSpells.setDebug(!MagicSpells.isDebug());
        issuer.sendMessage(MagicSpells.getTextColor() + "MagicSpells debug mode " + (MagicSpells.isDebug() ? "enabled" : "disabled") + ".");
    }

    @Subcommand(value="magicxp")
    @CommandAlias(value="magicxp")
    @Description(value="Display your MagicXp.")
    @HelpPermission(permission=Perm.COMMAND_MAGICXP)
    public void onShow(CommandIssuer issuer) {
        if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MAGICXP)) {
            return;
        }
        Player player = MagicCommand.getPlayerFromIssuer(issuer);
        if (player == null) {
            return;
        }
        MagicXpHandler xpHandler = MagicSpells.getMagicXpHandler();
        if (xpHandler == null) {
            throw new ConditionFailedException("The ManaXp system is not enabled.");
        }
        xpHandler.showXpInfo(player);
    }

    @Subcommand(value="cast")
    public class CastCommands
    extends BaseCommand {
        @Subcommand(value="self")
        @CommandAlias(value="c|cast")
        @CommandCompletion(value="@owned_spells @power @nothing")
        @Syntax(value="<spell> [-p:(power)] [spellArgs]")
        @Description(value="Cast a spell. (You can optionally define power: -p:1.0)")
        @HelpPermission(permission=Perm.COMMAND_CAST_SELF)
        public void onCastSelf(CommandIssuer issuer, String[] args2) {
            boolean noPowerPerm;
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_CAST_SELF)) {
                return;
            }
            if ((args2 = Util.splitParams(args2))[0].isEmpty()) {
                throw new InvalidCommandArgument();
            }
            if (args2[0].equals("forcecast")) {
                this.onCastAs(issuer, Arrays.copyOfRange(args2, 1, args2.length));
                return;
            }
            Spell spell = MagicCommand.getSpell(issuer, args2[0]);
            if (spell == null) {
                return;
            }
            if (MagicCommand.hasPowerArg(args2) && (noPowerPerm = MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_CAST_POWER, "You do not have permission to use the power parameter."))) {
                return;
            }
            float power = MagicCommand.getPowerFromArgs(args2);
            String[] spellArgs = MagicCommand.getCustomArgs(args2, 1);
            CommandSender sender = (CommandSender)issuer.getIssuer();
            if (sender instanceof ConsoleCommandSender) {
                boolean casted = spell.castFromConsole((CommandSender)issuer.getIssuer(), spellArgs);
                if (casted) {
                    issuer.sendMessage("Spell casted!");
                } else {
                    issuer.sendMessage("Spell failed to cast.");
                }
                return;
            }
            if (sender instanceof Player) {
                Player player = ((Player)sender).getPlayer();
                if (player == null) {
                    return;
                }
                if (spell.canCastByCommand()) {
                    MagicSpells.sendMessage(MagicSpells.getTextColor() + "You cannot cast this spell by commands.", (LivingEntity)player, null);
                    return;
                }
                if (!spell.isHelperSpell() && !MagicSpells.getSpellbook(player).hasSpell(spell)) {
                    MagicSpells.sendMessage(MagicSpells.getTextColor() + MagicSpells.getStrUnknownSpell(), (LivingEntity)player, null);
                    return;
                }
                if (spell.isValidItemForCastCommand(player.getInventory().getItemInMainHand())) {
                    MagicSpells.sendMessage(spell.getStrWrongCastItem(), (LivingEntity)player, null);
                    return;
                }
                spell.cast((LivingEntity)player, power, spellArgs);
                return;
            }
            if (sender instanceof LivingEntity) {
                LivingEntity livingEntity = (LivingEntity)sender;
                if (spell.canCastByCommand()) {
                    return;
                }
                if (spell.isValidItemForCastCommand(livingEntity.getActiveItem())) {
                    return;
                }
                spell.cast(livingEntity, power, spellArgs);
            }
        }

        @Subcommand(value="as")
        @CommandCompletion(value="@players @spells @power @nothing")
        @Syntax(value="<player/UUID> <spell> (-p:[power]) [spellArgs]")
        @Description(value="Force a player to cast a spell. (You can optionally define power: -p:1.0)")
        @HelpPermission(permission=Perm.COMMAND_CAST_AS)
        public void onCastAs(CommandIssuer issuer, String[] args2) {
            boolean noPowerPerm;
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_CAST_AS)) {
                return;
            }
            if ((args2 = Util.splitParams(args2)).length < 2) {
                throw new InvalidCommandArgument();
            }
            LivingEntity target = MagicCommand.getEntity(args2[0]);
            if (target == null) {
                throw new ConditionFailedException("Entity not found.");
            }
            Spell spell = MagicCommand.getSpell(issuer, args2[1]);
            if (spell == null) {
                return;
            }
            if (MagicCommand.hasPowerArg(args2) && (noPowerPerm = MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_CAST_POWER, "You do not have permission to use the power parameter."))) {
                return;
            }
            float power = MagicCommand.getPowerFromArgs(args2);
            String[] spellArgs = MagicCommand.getCustomArgs(args2, 2);
            spell.cast(target, power, spellArgs);
        }

        @Subcommand(value="on")
        @CommandCompletion(value="@players @spells @nothing")
        @Syntax(value="<player/UUID> <spell>")
        @Description(value="Cast a spell on an entity.")
        @HelpPermission(permission=Perm.COMMAND_CAST_ON)
        public void onCastOn(CommandIssuer issuer, String[] args2) {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_CAST_ON)) {
                return;
            }
            if ((args2 = Util.splitParams(args2)).length < 2) {
                throw new InvalidCommandArgument();
            }
            LivingEntity target = MagicCommand.getEntity(args2[0]);
            if (target == null) {
                throw new ConditionFailedException("Entity not found.");
            }
            Spell spell = MagicCommand.getSpell(issuer, args2[1]);
            if (spell == null) {
                return;
            }
            if (!(spell instanceof TargetedEntitySpell)) {
                throw new ConditionFailedException("Spell is not a targeted entity spell.");
            }
            TargetedEntitySpell newSpell = (TargetedEntitySpell)((Object)spell);
            boolean casted = issuer.getIssuer() instanceof LivingEntity ? newSpell.castAtEntity((LivingEntity)issuer.getIssuer(), target, 1.0f) : newSpell.castAtEntity(target, 1.0f);
            if (!casted) {
                throw new ConditionFailedException("Spell probably cannot be cast from console.");
            }
        }

        @Subcommand(value="at")
        @CommandCompletion(value="@spells @worlds @looking_at:X @looking_at:Y @looking_at:Z @looking_at:pitch @looking_at:yaw @nothing")
        @Syntax(value="<spell> [world] <x> <y> <z> [pitch] [yaw]")
        @Description(value="Cast a spell at a location.")
        @HelpPermission(permission=Perm.COMMAND_CAST_AT)
        public void onCastAt(CommandIssuer issuer, String[] args2) {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_CAST_AT)) {
                return;
            }
            if ((args2 = Util.splitParams(args2)).length < 4) {
                throw new InvalidCommandArgument();
            }
            Spell spell = MagicCommand.getSpell(issuer, args2[0]);
            if (spell == null) {
                return;
            }
            if (!(spell instanceof TargetedLocationSpell)) {
                throw new ConditionFailedException("Spell is not a targeted location spell.");
            }
            World world = null;
            float pitch = 0.0f;
            float yaw = 0.0f;
            int i = 0;
            if (!ACFUtil.isDouble(args2[1])) {
                if (args2.length < 5) {
                    throw new InvalidCommandArgument();
                }
                world = Bukkit.getWorld((String)args2[1]);
                i = 1;
            } else if (issuer.getIssuer() instanceof LivingEntity) {
                Location location = ((LivingEntity)issuer.getIssuer()).getLocation();
                world = location.getWorld();
                if (args2.length < 5) {
                    pitch = location.getPitch();
                    yaw = location.getYaw();
                }
            }
            if (world == null) {
                throw new ConditionFailedException("No world found.");
            }
            if (!ACFUtil.isDouble(args2[1 + i])) {
                throw new InvalidCommandArgument();
            }
            if (!ACFUtil.isDouble(args2[2 + i])) {
                throw new InvalidCommandArgument();
            }
            if (!ACFUtil.isDouble(args2[3 + i])) {
                throw new InvalidCommandArgument();
            }
            double x = ACFUtil.parseDouble(args2[1 + i]);
            double y = ACFUtil.parseDouble(args2[2 + i]);
            double z = ACFUtil.parseDouble(args2[3 + i]);
            if (args2.length > 4 + i) {
                if (!ACFUtil.isFloat(args2[4 + i])) {
                    throw new InvalidCommandArgument();
                }
                pitch = ACFUtil.parseFloat(args2[4 + i]).floatValue();
            }
            if (args2.length > 5 + i) {
                if (!ACFUtil.isFloat(args2[5 + i])) {
                    throw new InvalidCommandArgument();
                }
                yaw = ACFUtil.parseFloat(args2[5 + i]).floatValue();
            }
            Location location = new Location(world, x, y, z, pitch, yaw);
            TargetedLocationSpell newSpell = (TargetedLocationSpell)((Object)spell);
            boolean casted = issuer.getIssuer() instanceof LivingEntity ? newSpell.castAtLocation((LivingEntity)issuer.getIssuer(), location, 1.0f) : newSpell.castAtLocation(location, 1.0f);
            if (!casted) {
                throw new ConditionFailedException("Spell probably cannot be cast from console.");
            }
        }
    }

    @Subcommand(value="util")
    public class UtilCommands
    extends BaseCommand {
        @Subcommand(value="download")
        @Syntax(value="<url> <fileName>")
        @Description(value="Download a file from a specified URL and save it with the specified name. (The spell file prefix is not automatically added.)")
        @HelpPermission(permission=Perm.COMMAND_UTIL_DOWNLOAD)
        public void onDownload(CommandIssuer issuer, String[] args2) {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_UTIL_DOWNLOAD)) {
                return;
            }
            if (args2.length < 2) {
                throw new InvalidCommandArgument();
            }
            String fileName = args2[1] + ".yml";
            File file = new File(PLUGIN_FOLDER, fileName);
            if (file.exists()) {
                throw new ConditionFailedException("The file '" + fileName + "' already exists!");
            }
            boolean downloaded = Util.downloadFile(args2[0], file);
            if (!downloaded) {
                throw new ConditionFailedException("The file could not be downloaded.");
            }
            issuer.sendMessage(MagicSpells.getTextColor() + "SUCCESS! You will need reload the plugin to load new spells.");
        }

        @Subcommand(value="update")
        @Syntax(value="<url> <fileName>")
        @Description(value="This behaves the same as the download command, except it can overwrite existing files.")
        @HelpPermission(permission=Perm.COMMAND_UTIL_UPDATE)
        public void onUpdate(CommandIssuer issuer, String[] args2) {
            boolean renamed;
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_UTIL_UPDATE)) {
                return;
            }
            if (args2.length < 2) {
                throw new InvalidCommandArgument();
            }
            String fileName = args2[1];
            File updateFile = new File(PLUGIN_FOLDER, "update-" + fileName + ".yml");
            boolean downloaded = Util.downloadFile(args2[0], updateFile);
            if (!downloaded) {
                throw new ConditionFailedException("Update file failed to download.");
            }
            File oldFile = new File(PLUGIN_FOLDER, fileName + ".yml");
            if (oldFile.exists()) {
                boolean deleted = oldFile.delete();
                if (!deleted) {
                    throw new ConditionFailedException("Old file could not be deleted. Aborting update, please delete the update file: '" + updateFile.getName() + "'");
                }
                issuer.sendMessage(MagicSpells.getTextColor() + "Old file successfully deleted.");
            }
            if (!(renamed = updateFile.renameTo(new File(PLUGIN_FOLDER, fileName + ".yml")))) {
                throw new ConditionFailedException("Failed to rename the update file, update failed");
            }
            issuer.sendMessage(MagicSpells.getTextColor() + "Successfully renamed the update file to '" + fileName + ".yml'. You will need reload the plugin to load new spells.");
        }

        @Subcommand(value="saveskin")
        @CommandCompletion(value="@players @nothing")
        @Syntax(value="[player]")
        @Description(value="Save a player's current skin data to a readable file.")
        @HelpPermission(permission=Perm.COMMAND_UTIL_SAVE_SKIN)
        public void onSaveSkin(CommandIssuer issuer, @Optional Player player) {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_UTIL_SAVE_SKIN)) {
                return;
            }
            if (player == null) {
                player = MagicCommand.getPlayerFromIssuer(issuer);
            }
            if (player == null) {
                return;
            }
            String data = MagicSpells.getVolatileCodeHandler().getSkinData(player);
            File folder = new File(MagicSpells.getInstance().getDataFolder(), "skins");
            if (!folder.exists()) {
                folder.mkdir();
            }
            File file = new File(folder, System.currentTimeMillis() + ".yml");
            try {
                FileWriter writer = new FileWriter(file);
                writer.write(data);
                ((Writer)writer).flush();
                ((Writer)writer).close();
            }
            catch (Exception e) {
                e.printStackTrace();
            }
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " skin was saved.");
        }
    }

    @Subcommand(value="variable")
    public class VariableCommands
    extends BaseCommand {
        @Subcommand(value="show")
        @CommandCompletion(value="@variables @players @nothing")
        @Syntax(value="<variable> [player]")
        @Description(value="Display value of a variable.")
        @HelpPermission(permission=Perm.COMMAND_VARIABLE_SHOW)
        public void onShowVariable(CommandIssuer issuer, String[] args2) {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_VARIABLE_SHOW)) {
                return;
            }
            if (args2.length == 0) {
                throw new InvalidCommandArgument();
            }
            Variable variable = MagicSpells.getVariableManager().getVariable(args2[0]);
            if (variable == null) {
                throw new ConditionFailedException("No matching variable found: '" + args2[0] + "'");
            }
            Player player = args2.length == 1 ? MagicCommand.getPlayerFromIssuer(issuer) : ACFBukkitUtil.findPlayerSmart(issuer, args2[1]);
            if (player == null) {
                return;
            }
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " variable value for " + args2[0] + " is: " + variable.getStringValue(player));
        }

        @Subcommand(value="modify")
        @CommandCompletion(value="@variables @players @nothing")
        @Syntax(value="<variable> <player> <varMod>")
        @Description(value="Modify a variable's value.")
        @HelpPermission(permission=Perm.COMMAND_VARIABLE_MODIFY)
        public void onModifyVariable(CommandIssuer issuer, String[] args2) {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_VARIABLE_MODIFY)) {
                return;
            }
            if (args2.length < 3) {
                throw new InvalidCommandArgument();
            }
            String variableName = args2[0];
            Variable variable = MagicSpells.getVariableManager().getVariable(variableName);
            if (variable == null) {
                throw new ConditionFailedException("No matching variable found: '" + variableName + "'");
            }
            Player player = null;
            if (ACFBukkitUtil.isValidName(args2[1]) && ((player = Bukkit.getPlayer((String)args2[1])) == null || !player.isOnline())) {
                throw new ConditionFailedException("No matching player found: '" + args2[1] + "'");
            }
            String playerName = player == null ? "-" : player.getName();
            VariableMod variableMod = new VariableMod(String.join((CharSequence)" ", Arrays.copyOfRange(args2, 2, args2.length)));
            String oldValue = MagicSpells.getVariableManager().getStringValue(variableName, playerName);
            MagicSpells.getVariableManager().processVariableMods(variableName, variableMod, player, player, null);
            String message = player == null ? "Value" : TxtUtil.getPossessiveName(playerName) + " value";
            issuer.sendMessage(MagicSpells.getTextColor() + message + " of '" + variableName + "' was modified: '" + oldValue + "' to '" + MagicSpells.getVariableManager().getStringValue(variableName, playerName) + "'.");
        }
    }

    @Subcommand(value="mana")
    @Conditions(value="mana_is_enabled")
    public class ManaCommands
    extends BaseCommand {
        @Subcommand(value="show")
        @CommandAlias(value="mana")
        @Description(value="Display your mana.")
        @HelpPermission(permission=Perm.COMMAND_MANA_SHOW)
        public void onShow(CommandIssuer issuer) {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MANA_SHOW)) {
                return;
            }
            Player player = MagicCommand.getPlayerFromIssuer(issuer);
            if (player == null) {
                return;
            }
            MagicSpells.getManaHandler().showMana(player, true);
        }

        @Subcommand(value="reset")
        @CommandCompletion(value="@players @nothing")
        @Syntax(value="[player]")
        @Description(value="Reset mana of yourself or another player.")
        @HelpPermission(permission=Perm.COMMAND_MANA_RESET)
        public void onReset(CommandIssuer issuer, @Optional OnlinePlayer onlinePlayer) {
            Player player;
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MANA_RESET)) {
                return;
            }
            Player player2 = player = onlinePlayer == null ? MagicCommand.getPlayerFromIssuer(issuer) : onlinePlayer.getPlayer();
            if (player == null) {
                return;
            }
            MagicSpells.getManaHandler().createManaBar(player);
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " mana was reset.");
        }

        @Subcommand(value="setmax")
        @CommandCompletion(value="@players @nothing")
        @Syntax(value="[player] <amount>")
        @Description(value="Set the max mana of yourself or another player.")
        @HelpPermission(permission=Perm.COMMAND_MANA_SET_MAX)
        public void onSetMax(CommandIssuer issuer, String[] args2) {
            int amount;
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MANA_SET_MAX)) {
                return;
            }
            if (args2.length < 1) {
                throw new InvalidCommandArgument();
            }
            Player player = null;
            if (ACFUtil.isInteger(args2[0])) {
                amount = Integer.parseInt(args2[0]);
            } else {
                if (args2.length < 2) {
                    throw new InvalidCommandArgument();
                }
                player = ACFBukkitUtil.findPlayerSmart(issuer, args2[0]);
                if (player == null) {
                    throw new InvalidCommandArgument();
                }
                if (!ACFUtil.isInteger(args2[1])) {
                    throw new InvalidCommandArgument();
                }
                amount = Integer.parseInt(args2[1]);
            }
            if (player == null) {
                player = MagicCommand.getPlayerFromIssuer(issuer);
            }
            if (player == null) {
                return;
            }
            MagicSpells.getManaHandler().setMaxMana(player, amount);
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " max mana set to " + amount + ".");
        }

        @Subcommand(value="add")
        @CommandCompletion(value="@players @nothing")
        @Syntax(value="[player] <amount>")
        @Description(value="Add mana to yourself or another player.")
        @HelpPermission(permission=Perm.COMMAND_MANA_ADD)
        public void onAdd(CommandIssuer issuer, String[] args2) {
            int amount;
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MANA_ADD)) {
                return;
            }
            if (args2.length < 1) {
                throw new InvalidCommandArgument();
            }
            Player player = null;
            if (ACFUtil.isInteger(args2[0])) {
                amount = Integer.parseInt(args2[0]);
            } else {
                if (args2.length < 2) {
                    throw new InvalidCommandArgument();
                }
                player = ACFBukkitUtil.findPlayerSmart(issuer, args2[0]);
                if (player == null) {
                    throw new InvalidCommandArgument();
                }
                if (!ACFUtil.isInteger(args2[1])) {
                    throw new InvalidCommandArgument();
                }
                amount = Integer.parseInt(args2[1]);
            }
            if (player == null) {
                player = MagicCommand.getPlayerFromIssuer(issuer);
            }
            if (player == null) {
                return;
            }
            MagicSpells.getManaHandler().addMana(player, amount, ManaChangeReason.OTHER);
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " mana was modified by " + amount + ".");
        }

        @Subcommand(value="remove")
        @CommandCompletion(value="@players @nothing")
        @Syntax(value="[player] <amount>")
        @Description(value="Remove mana from yourself or another player.")
        @HelpPermission(permission=Perm.COMMAND_MANA_REMOVE)
        public void onRemove(CommandIssuer issuer, String[] args2) {
            int amount;
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MANA_REMOVE)) {
                return;
            }
            if (args2.length < 1) {
                throw new InvalidCommandArgument();
            }
            Player player = null;
            if (ACFUtil.isInteger(args2[0])) {
                amount = Integer.parseInt(args2[0]);
            } else {
                if (args2.length < 2) {
                    throw new InvalidCommandArgument();
                }
                player = ACFBukkitUtil.findPlayerSmart(issuer, args2[0]);
                if (player == null) {
                    throw new InvalidCommandArgument();
                }
                if (!ACFUtil.isInteger(args2[1])) {
                    throw new InvalidCommandArgument();
                }
                amount = Integer.parseInt(args2[1]);
            }
            if (player == null) {
                player = MagicCommand.getPlayerFromIssuer(issuer);
            }
            if (player == null) {
                return;
            }
            MagicSpells.getManaHandler().removeMana(player, amount, ManaChangeReason.OTHER);
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " mana was modified by " + amount + ".");
        }

        @Subcommand(value="set")
        @CommandCompletion(value="@players @nothing")
        @Syntax(value="[player] <amount>")
        @Description(value="Set your or another player's mana to a new value.")
        @HelpPermission(permission=Perm.COMMAND_MANA_SET)
        public void onSet(CommandIssuer issuer, String[] args2) {
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MANA_SET)) {
                return;
            }
            if (args2.length < 1) {
                throw new InvalidCommandArgument();
            }
            String amount = "";
            Player player = null;
            if (ACFUtil.isInteger(args2[0].replace("%", ""))) {
                amount = args2[0];
            } else {
                if (args2.length < 2) {
                    throw new InvalidCommandArgument();
                }
                player = ACFBukkitUtil.findPlayerSmart(issuer, args2[0]);
                if (player == null) {
                    throw new InvalidCommandArgument();
                }
                if (!ACFUtil.isInteger(args2[1])) {
                    throw new InvalidCommandArgument();
                }
                amount = args2[1];
            }
            if (player == null) {
                player = MagicCommand.getPlayerFromIssuer(issuer);
            }
            if (player == null) {
                return;
            }
            if (amount.contains("%")) {
                int newAmount = MagicSpells.getManaHandler().getMaxMana(player) * Integer.parseInt(amount.replace("%", "")) / 100;
                MagicSpells.getManaHandler().setMana(player, newAmount, ManaChangeReason.OTHER);
                issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " mana was set to " + newAmount + ".");
                return;
            }
            MagicSpells.getManaHandler().setMana(player, Integer.parseInt(amount), ManaChangeReason.OTHER);
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " mana was set to " + amount + ".");
        }

        @Subcommand(value="updaterank")
        @CommandCompletion(value="@players @nothing")
        @Syntax(value="[player]")
        @Description(value="Update your or another player's mana rank.")
        @HelpPermission(permission=Perm.COMMAND_MANA_UPDATE_RANK)
        public void onUpdateManaRank(CommandIssuer issuer, @Optional OnlinePlayer onlinePlayer) {
            Player player;
            if (MagicCommand.noPermission((CommandSender)issuer.getIssuer(), Perm.COMMAND_MANA_UPDATE_RANK)) {
                return;
            }
            Player player2 = player = onlinePlayer == null ? MagicCommand.getPlayerFromIssuer(issuer) : onlinePlayer.getPlayer();
            if (player == null) {
                return;
            }
            boolean updated = MagicSpells.getManaHandler().updateManaRankIfNecessary(player);
            MagicSpells.getManaHandler().showMana(player);
            String status = updated ? "updated" : "already correct";
            issuer.sendMessage(MagicSpells.getTextColor() + TxtUtil.getPossessiveName(player.getName()) + " mana rank was " + status + ".");
        }
    }
}

