/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Server
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandException
 *  org.bukkit.command.CommandMap
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.PluginIdentifiableCommand
 *  org.bukkit.command.SimpleCommandMap
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Listener
 *  org.bukkit.help.GenericCommandHelpTopic
 *  org.bukkit.inventory.ItemFactory
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.PluginManager
 *  org.bukkit.plugin.java.JavaPlugin
 *  org.bukkit.scheduler.BukkitScheduler
 *  org.bukkit.scheduler.BukkitTask
 *  org.bukkit.scoreboard.ScoreboardManager
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.ACFBukkitHelpTopic;
import com.nisovin.magicspells.shaded.acf.ACFBukkitListener;
import com.nisovin.magicspells.shaded.acf.ACFPatterns;
import com.nisovin.magicspells.shaded.acf.ACFUtil;
import com.nisovin.magicspells.shaded.acf.BaseCommand;
import com.nisovin.magicspells.shaded.acf.BukkitCommandCompletionContext;
import com.nisovin.magicspells.shaded.acf.BukkitCommandCompletions;
import com.nisovin.magicspells.shaded.acf.BukkitCommandContexts;
import com.nisovin.magicspells.shaded.acf.BukkitCommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.BukkitCommandIssuer;
import com.nisovin.magicspells.shaded.acf.BukkitConditionContext;
import com.nisovin.magicspells.shaded.acf.BukkitLocales;
import com.nisovin.magicspells.shaded.acf.BukkitMessageFormatter;
import com.nisovin.magicspells.shaded.acf.BukkitRegisteredCommand;
import com.nisovin.magicspells.shaded.acf.BukkitRootCommand;
import com.nisovin.magicspells.shaded.acf.CommandCompletions;
import com.nisovin.magicspells.shaded.acf.CommandContexts;
import com.nisovin.magicspells.shaded.acf.CommandIssuer;
import com.nisovin.magicspells.shaded.acf.CommandManager;
import com.nisovin.magicspells.shaded.acf.CommandParameter;
import com.nisovin.magicspells.shaded.acf.LogLevel;
import com.nisovin.magicspells.shaded.acf.MessageType;
import com.nisovin.magicspells.shaded.acf.ProxyCommandMap;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import com.nisovin.magicspells.shaded.acf.RootCommand;
import com.nisovin.magicspells.shaded.acf.apachecommonslang.ApacheCommonsExceptionUtil;
import com.nisovin.magicspells.shaded.acf.lib.timings.MCTiming;
import com.nisovin.magicspells.shaded.acf.lib.timings.TimingManager;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Server;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginIdentifiableCommand;
import org.bukkit.command.SimpleCommandMap;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.help.GenericCommandHelpTopic;
import org.bukkit.inventory.ItemFactory;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.bukkit.scoreboard.ScoreboardManager;
import org.jetbrains.annotations.NotNull;

public class BukkitCommandManager
extends CommandManager<CommandSender, BukkitCommandIssuer, ChatColor, BukkitMessageFormatter, BukkitCommandExecutionContext, BukkitConditionContext> {
    protected final Plugin plugin;
    private final CommandMap commandMap;
    private final TimingManager timingManager;
    private final BukkitTask localeTask;
    private final Logger logger;
    public final Integer mcMinorVersion;
    public final Integer mcPatchVersion;
    protected Map<String, Command> knownCommands = new HashMap<String, Command>();
    protected Map<String, BukkitRootCommand> registeredCommands = new HashMap<String, BukkitRootCommand>();
    protected BukkitCommandContexts contexts;
    protected BukkitCommandCompletions completions;
    MCTiming commandTiming;
    protected BukkitLocales locales;
    protected Map<UUID, String> issuersLocaleString = new ConcurrentHashMap<UUID, String>();
    private boolean cantReadLocale = false;
    protected boolean autoDetectFromClient = true;

    public BukkitCommandManager(Plugin plugin) {
        this.plugin = plugin;
        String prefix = this.plugin.getDescription().getPrefix();
        this.logger = Logger.getLogger(prefix != null ? prefix : this.plugin.getName());
        this.timingManager = TimingManager.of(plugin);
        this.commandTiming = this.timingManager.of("Commands");
        this.commandMap = this.hookCommandMap();
        this.defaultFormatter = new BukkitMessageFormatter(ChatColor.RED, ChatColor.YELLOW, ChatColor.RED);
        this.formatters.put(MessageType.ERROR, this.defaultFormatter);
        this.formatters.put(MessageType.SYNTAX, new BukkitMessageFormatter(ChatColor.YELLOW, ChatColor.GREEN, ChatColor.WHITE));
        this.formatters.put(MessageType.INFO, new BukkitMessageFormatter(ChatColor.BLUE, ChatColor.DARK_GREEN, ChatColor.GREEN));
        this.formatters.put(MessageType.HELP, new BukkitMessageFormatter(ChatColor.AQUA, ChatColor.GREEN, ChatColor.YELLOW));
        Pattern versionPattern = Pattern.compile("\\(MC: (\\d)\\.(\\d+)\\.?(\\d+?)?\\)");
        Matcher matcher = versionPattern.matcher(Bukkit.getVersion());
        if (matcher.find()) {
            this.mcMinorVersion = ACFUtil.parseInt(matcher.toMatchResult().group(2), 0);
            this.mcPatchVersion = ACFUtil.parseInt(matcher.toMatchResult().group(3), 0);
        } else {
            this.mcMinorVersion = -1;
            this.mcPatchVersion = -1;
        }
        Bukkit.getHelpMap().registerHelpTopicFactory(BukkitRootCommand.class, command -> {
            if (this.hasUnstableAPI("help")) {
                return new ACFBukkitHelpTopic(this, (BukkitRootCommand)command);
            }
            return new GenericCommandHelpTopic(command);
        });
        Bukkit.getPluginManager().registerEvents((Listener)new ACFBukkitListener(this, plugin), plugin);
        this.getLocales();
        this.localeTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            if (this.cantReadLocale || !this.autoDetectFromClient) {
                return;
            }
            Bukkit.getOnlinePlayers().forEach(this::readPlayerLocale);
        }, 30L, 30L);
        this.registerDependency(plugin.getClass(), plugin);
        this.registerDependency(Logger.class, plugin.getLogger());
        this.registerDependency(FileConfiguration.class, plugin.getConfig());
        this.registerDependency(FileConfiguration.class, "config", plugin.getConfig());
        this.registerDependency(Plugin.class, plugin);
        this.registerDependency(JavaPlugin.class, plugin);
        this.registerDependency(PluginManager.class, Bukkit.getPluginManager());
        this.registerDependency(Server.class, Bukkit.getServer());
        this.registerDependency(BukkitScheduler.class, Bukkit.getScheduler());
        this.registerDependency(ScoreboardManager.class, Bukkit.getScoreboardManager());
        this.registerDependency(ItemFactory.class, Bukkit.getItemFactory());
    }

    @NotNull
    private CommandMap hookCommandMap() {
        Object commandMap = null;
        try {
            Server server = Bukkit.getServer();
            Method getCommandMap = server.getClass().getDeclaredMethod("getCommandMap", new Class[0]);
            getCommandMap.setAccessible(true);
            commandMap = (CommandMap)getCommandMap.invoke((Object)server, new Object[0]);
            if (!SimpleCommandMap.class.isAssignableFrom(commandMap.getClass())) {
                this.log(LogLevel.ERROR, "ERROR: CommandMap has been hijacked! Offending command map is located at: " + commandMap.getClass().getName());
                this.log(LogLevel.ERROR, "We are going to try to hijack it back and resolve this, but you are now in dangerous territory.");
                this.log(LogLevel.ERROR, "We can not guarantee things are going to work.");
                Field cmField = server.getClass().getDeclaredField("commandMap");
                commandMap = new ProxyCommandMap(this, (CommandMap)commandMap);
                cmField.set(server, commandMap);
                this.log(LogLevel.INFO, "Injected Proxy Command Map... good luck...");
            }
            Field knownCommands = SimpleCommandMap.class.getDeclaredField("knownCommands");
            knownCommands.setAccessible(true);
            this.knownCommands = (Map)knownCommands.get(commandMap);
        }
        catch (Exception e) {
            this.log(LogLevel.ERROR, "Failed to get Command Map. ACF will not function.");
            ACFUtil.sneaky(e);
        }
        return commandMap;
    }

    public Plugin getPlugin() {
        return this.plugin;
    }

    @Override
    public boolean isCommandIssuer(Class<?> type) {
        return CommandSender.class.isAssignableFrom(type);
    }

    @Override
    public synchronized CommandContexts<BukkitCommandExecutionContext> getCommandContexts() {
        if (this.contexts == null) {
            this.contexts = new BukkitCommandContexts(this);
        }
        return this.contexts;
    }

    @Override
    public synchronized CommandCompletions<BukkitCommandCompletionContext> getCommandCompletions() {
        if (this.completions == null) {
            this.completions = new BukkitCommandCompletions(this);
        }
        return this.completions;
    }

    @Override
    public BukkitLocales getLocales() {
        if (this.locales == null) {
            this.locales = new BukkitLocales(this);
            this.locales.loadLanguages();
        }
        return this.locales;
    }

    @Override
    public boolean hasRegisteredCommands() {
        return !this.registeredCommands.isEmpty();
    }

    public void registerCommand(BaseCommand command, boolean force) {
        String plugin = this.plugin.getName().toLowerCase(Locale.ENGLISH);
        command.onRegister(this);
        for (Map.Entry<String, RootCommand> entry : command.registeredCommands.entrySet()) {
            String commandName = entry.getKey().toLowerCase(Locale.ENGLISH);
            BukkitRootCommand bukkitCommand = (BukkitRootCommand)entry.getValue();
            if (!bukkitCommand.isRegistered) {
                Command oldCommand = this.commandMap.getCommand(commandName);
                if (oldCommand instanceof PluginIdentifiableCommand && ((PluginIdentifiableCommand)oldCommand).getPlugin() == this.plugin) {
                    this.knownCommands.remove(commandName);
                    oldCommand.unregister(this.commandMap);
                } else if (oldCommand != null && force) {
                    this.knownCommands.remove(commandName);
                    for (Map.Entry<String, Command> ce : this.knownCommands.entrySet()) {
                        String[] split;
                        String key = ce.getKey();
                        Command value = ce.getValue();
                        if (!key.contains(":") || !oldCommand.equals(value) || (split = ACFPatterns.COLON.split(key, 2)).length <= 1) continue;
                        oldCommand.unregister(this.commandMap);
                        oldCommand.setLabel(split[0] + ":" + command.getName());
                        oldCommand.register(this.commandMap);
                    }
                }
                this.commandMap.register(commandName, plugin, (Command)bukkitCommand);
            }
            bukkitCommand.isRegistered = true;
            this.registeredCommands.put(commandName, bukkitCommand);
        }
    }

    @Override
    public void registerCommand(BaseCommand command) {
        this.registerCommand(command, false);
    }

    public void unregisterCommand(BaseCommand command) {
        for (RootCommand rootcommand : command.registeredCommands.values()) {
            BukkitRootCommand bukkitCommand = (BukkitRootCommand)rootcommand;
            bukkitCommand.getSubCommands().values().removeAll(command.subCommands.values());
            if (!bukkitCommand.isRegistered || !bukkitCommand.getSubCommands().isEmpty()) continue;
            this.unregisterCommand(bukkitCommand);
            bukkitCommand.isRegistered = false;
        }
    }

    @Deprecated
    public void unregisterCommand(BukkitRootCommand command) {
        String plugin = this.plugin.getName().toLowerCase(Locale.ENGLISH);
        command.unregister(this.commandMap);
        String key = command.getName();
        Command registered = this.knownCommands.get(key);
        if (command.equals(registered)) {
            this.knownCommands.remove(key);
        }
        this.knownCommands.remove(plugin + ":" + key);
        this.registeredCommands.remove(key);
    }

    public void unregisterCommands() {
        for (String key : new HashSet<String>(this.registeredCommands.keySet())) {
            this.unregisterCommand(this.registeredCommands.get(key));
        }
    }

    private Field getEntityField(Player player) throws NoSuchFieldException {
        for (Class<?> cls = player.getClass(); cls != Object.class; cls = cls.getSuperclass()) {
            if (!cls.getName().endsWith("CraftEntity")) continue;
            Field field = cls.getDeclaredField("entity");
            field.setAccessible(true);
            return field;
        }
        return null;
    }

    public Locale setPlayerLocale(Player player, Locale locale) {
        return this.setIssuerLocale(player, locale);
    }

    void readPlayerLocale(Player player) {
        if (!player.isOnline() || this.cantReadLocale) {
            return;
        }
        try {
            Field entityField = this.getEntityField(player);
            if (entityField == null) {
                return;
            }
            Object nmsPlayer = entityField.get(player);
            if (nmsPlayer != null) {
                UUID playerUniqueId;
                Field localeField = nmsPlayer.getClass().getDeclaredField("locale");
                localeField.setAccessible(true);
                Object localeString = localeField.get(nmsPlayer);
                if (localeString instanceof String && !localeString.equals(this.issuersLocaleString.get(playerUniqueId = player.getUniqueId()))) {
                    String[] split = ACFPatterns.UNDERSCORE.split((String)localeString);
                    Locale locale = split.length > 1 ? new Locale(split[0], split[1]) : new Locale(split[0]);
                    Locale prev = this.issuersLocale.put(playerUniqueId, locale);
                    this.issuersLocaleString.put(playerUniqueId, (String)localeString);
                    if (!Objects.equals(locale, prev)) {
                        this.notifyLocaleChange(this.getCommandIssuer(player), prev, locale);
                    }
                }
            }
        }
        catch (Exception e) {
            this.cantReadLocale = true;
            this.localeTask.cancel();
            this.log(LogLevel.INFO, "Can't read players locale, you will be unable to automatically detect players language. Only Bukkit 1.7+ is supported for this.", e);
        }
    }

    public TimingManager getTimings() {
        return this.timingManager;
    }

    @Override
    public RootCommand createRootCommand(String cmd) {
        return new BukkitRootCommand(this, cmd);
    }

    @Override
    public Collection<RootCommand> getRegisteredRootCommands() {
        return Collections.unmodifiableCollection(this.registeredCommands.values());
    }

    @Override
    public BukkitCommandIssuer getCommandIssuer(Object issuer) {
        if (!(issuer instanceof CommandSender)) {
            throw new IllegalArgumentException(issuer.getClass().getName() + " is not a Command Issuer.");
        }
        return new BukkitCommandIssuer(this, (CommandSender)issuer);
    }

    @Override
    public BukkitCommandExecutionContext createCommandContext(RegisteredCommand command, CommandParameter parameter, CommandIssuer sender, List<String> args2, int i, Map<String, Object> passedArgs) {
        return new BukkitCommandExecutionContext(command, parameter, (BukkitCommandIssuer)sender, args2, i, passedArgs);
    }

    @Override
    public BukkitCommandCompletionContext createCompletionContext(RegisteredCommand command, CommandIssuer sender, String input, String config, String[] args2) {
        return new BukkitCommandCompletionContext(command, (BukkitCommandIssuer)sender, input, config, args2);
    }

    @Override
    public RegisteredCommand createRegisteredCommand(BaseCommand command, String cmdName, Method method, String prefSubCommand) {
        return new BukkitRegisteredCommand(command, cmdName, method, prefSubCommand);
    }

    @Override
    public BukkitConditionContext createConditionContext(CommandIssuer issuer, String config) {
        return new BukkitConditionContext((BukkitCommandIssuer)issuer, config);
    }

    @Override
    public void log(LogLevel level, String message, Throwable throwable) {
        Level logLevel = level == LogLevel.INFO ? Level.INFO : Level.SEVERE;
        this.logger.log(logLevel, "[ACF] " + message);
        if (throwable != null) {
            for (String line : ACFPatterns.NEWLINE.split(ApacheCommonsExceptionUtil.getFullStackTrace(throwable))) {
                this.logger.log(logLevel, "[ACF] " + line);
            }
        }
    }

    public boolean usePerIssuerLocale(boolean usePerIssuerLocale, boolean autoDetectFromClient) {
        boolean old = this.usePerIssuerLocale;
        this.usePerIssuerLocale = usePerIssuerLocale;
        this.autoDetectFromClient = autoDetectFromClient;
        return old;
    }

    @Override
    public String getCommandPrefix(CommandIssuer issuer) {
        return issuer.isPlayer() ? "/" : "";
    }

    @Override
    protected boolean handleUncaughtException(BaseCommand scope, RegisteredCommand registeredCommand, CommandIssuer sender, List<String> args2, Throwable t) {
        if (t instanceof CommandException && t.getCause() != null && t.getMessage().startsWith("Unhandled exception")) {
            t = t.getCause();
        }
        return super.handleUncaughtException(scope, registeredCommand, sender, args2, t);
    }
}

