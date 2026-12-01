/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Material
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.EntityType
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.permissions.Permission
 *  org.bukkit.permissions.PermissionDefault
 *  org.bukkit.plugin.EventExecutor
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.PluginManager
 *  org.bukkit.plugin.java.JavaPlugin
 */
package com.nisovin.magicspells;

import catt.snoop.magicspell112.mana.ManaHandler;
import catt.snoop.magicspell112.mana.ManaSystem;
import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicLogger;
import com.nisovin.magicspells.Perm;
import com.nisovin.magicspells.Spell;
import com.nisovin.magicspells.Spellbook;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.commands.CommandHelpFilter;
import com.nisovin.magicspells.commands.MagicCommand;
import com.nisovin.magicspells.events.ConditionsLoadingEvent;
import com.nisovin.magicspells.events.MagicSpellsLoadedEvent;
import com.nisovin.magicspells.events.MagicSpellsLoadingEvent;
import com.nisovin.magicspells.events.PassiveListenersLoadingEvent;
import com.nisovin.magicspells.events.SpellEffectsLoadingEvent;
import com.nisovin.magicspells.events.SpellLearnEvent;
import com.nisovin.magicspells.events.VariablesLoadingEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.handlers.LifeLengthTracker;
import com.nisovin.magicspells.handlers.MagicXpHandler;
import com.nisovin.magicspells.handlers.MoneyHandler;
import com.nisovin.magicspells.handlers.RecipeHandler;
import com.nisovin.magicspells.listeners.CastListener;
import com.nisovin.magicspells.listeners.ConsumeListener;
import com.nisovin.magicspells.listeners.DanceCastListener;
import com.nisovin.magicspells.listeners.MagicChatListener;
import com.nisovin.magicspells.listeners.MagicPlayerListener;
import com.nisovin.magicspells.listeners.MagicSpellListener;
import com.nisovin.magicspells.listeners.RightClickListener;
import com.nisovin.magicspells.listeners.VariableListener;
import com.nisovin.magicspells.shaded.acf.PaperCommandManager;
import com.nisovin.magicspells.shaded.effectlib.EffectManager;
import com.nisovin.magicspells.spells.PassiveSpell;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.Metrics;
import com.nisovin.magicspells.util.OverridePriority;
import com.nisovin.magicspells.util.SpellAnimation;
import com.nisovin.magicspells.util.TxtUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.CompatBasics;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.nisovin.magicspells.util.managers.AttributeManager;
import com.nisovin.magicspells.util.managers.BossBarManager;
import com.nisovin.magicspells.util.managers.BuffManager;
import com.nisovin.magicspells.util.managers.ConditionManager;
import com.nisovin.magicspells.util.managers.ExperienceBarManager;
import com.nisovin.magicspells.util.managers.PassiveManager;
import com.nisovin.magicspells.util.managers.SpellEffectManager;
import com.nisovin.magicspells.util.managers.VariableManager;
import com.nisovin.magicspells.util.prompt.PromptType;
import com.nisovin.magicspells.volatilecode.ManagerVolatile;
import com.nisovin.magicspells.volatilecode.VolatileCodeDisabled;
import com.nisovin.magicspells.volatilecode.VolatileCodeHandle;
import java.io.File;
import java.io.FileWriter;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.PrintWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Level;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.permissions.Permission;
import org.bukkit.permissions.PermissionDefault;
import org.bukkit.plugin.EventExecutor;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.SimplePluginManager;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.metadata.FixedMetadataValue;

public class MagicSpells
extends JavaPlugin {
    public static MagicSpells plugin;
    private static final String MMOITEMS_DAMAGE_BYPASS_METADATA = "magicspells-pain-mmoitems-bypass";
    private static final FilenameFilter CLASS_DIRECTORY_FILTER;
    private static final List<ClassLoader> classLoaders;
    public static final String[] NULL_ARGS;
    private Set<Material> losTransparentBlocks;
    private List<Material> ignoreCastItemDurability;
    private Map<EntityType, String> entityNames;
    private Map<String, Long> profilingTotalTime;
    private Map<String, Integer> profilingRuns;
    private Map<String, Spell> spells;
    private Map<String, Spell> spellNames;
    private Map<String, Spell> incantations;
    private Map<String, Spellbook> spellbooks;
    private List<Spell> spellsOrdered;
    private ManaHandler manaHandler;
    private MoneyHandler moneyHandler;
    private MagicXpHandler magicXpHandler;
    private VolatileCodeHandle volatileCodeHandle;
    private BuffManager buffManager;
    private EffectManager effectManager;
    private BossBarManager bossBarManager;
    private VariableManager variableManager;
    private AttributeManager attributeManager;
    private PassiveManager passiveManager;
    private SpellEffectManager spellEffectManager;
    private ConditionManager conditionManager;
    private NoMagicZoneManager zoneManager;
    private PaperCommandManager commandManager;
    private ExperienceBarManager expBarManager;
    private MagicConfig config;
    private MagicLogger magicLogger;
    private LifeLengthTracker lifeLengthTracker;
    boolean debug;
    boolean debugNull;
    boolean debugNumberFormat;
    boolean tabCompleteInternalNames;
    boolean enableProfiling;
    boolean enableErrorLogging;
    boolean hideMagicItemTooltips;
    boolean ignoreCastItemData;
    boolean ignoreCastItemNames;
    boolean ignoreCastItemAmount;
    boolean ignoreCastItemEnchants;
    boolean ignoreCastItemNameColors;
    boolean ignoreCastItemBreakability;
    boolean ignoreCastItemColor;
    boolean ignoreCastItemPotionType;
    boolean ignoreCastItemTitle;
    boolean ignoreCastItemAuthor;
    boolean ignoreCastItemLore;
    boolean ignoreCastItemCustomModelData;
    boolean castOnAnimate;
    boolean enableManaSystem;
    boolean ignoreCastPerms;
    boolean opsHaveAllSpells;
    boolean ignoreGrantPerms;
    boolean checkWorldPvpFlag;
    boolean allowCastWithFist;
    boolean castWithLeftClick;
    boolean castWithRightClick;
    boolean reverseBowCycleButtons;
    boolean bowCycleSpellsSneaking;
    boolean allowCycleToNoSpell;
    boolean checkScoreboardTeams;
    boolean defaultAllPermsFalse;
    boolean enableTempGrantPerms;
    boolean ignoreDefaultBindings;
    boolean useExpBarAsCastTimeBar;
    boolean alwaysShowMessageOnCycle;
    boolean onlyCycleToCastableSpells;
    boolean ignoreGrantPermsFakeValue;
    boolean cycleSpellsOnOffhandAction;
    boolean separatePlayerSpellsPerWorld;
    boolean showStrCostOnMissingReagents;
    boolean cooldownsPersistThroughReload;
    public boolean allowAnticheatIntegrations;
    int debugLevel;
    int spellIconSlot;
    private int globalRadius;
    int globalCooldown;
    int broadcastRange;
    long lastReloadTime = 0L;
    ChatColor textColor;
    String strCantCast;
    String strCantBind;
    String strWrongWorld;
    String strOnCooldown;
    String strSpellChange;
    String strConsoleName;
    String strUnknownSpell;
    String strXpAutoLearned;
    String strMissingReagents;
    String strSpellChangeEmpty;
    String soundFailOnCooldown;
    String soundFailMissingReagents;
    private static final int LONG_LOAD_THRESHOLD = 50;
    private static final Pattern chatVarMatchPattern;
    private static final Pattern chatPlayerVarMatchPattern;
    private static final Pattern chatTargetedVarMatchPattern;
    private static final Pattern argumentSubstitutionPattern;

    public void onEnable() {
        this.load();
        new Metrics(this);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void load() {
        ConsumeListener consumeListener;
        RightClickListener rightClickListener;
        Set<String> magicItems;
        plugin = this;
        PluginManager pm = plugin.getServer().getPluginManager();
        this.effectManager = new EffectManager((Plugin)this);
        this.effectManager.enableDebug(this.debug);
        this.commandManager = new PaperCommandManager((Plugin)plugin);
        this.spells = new HashMap<String, Spell>();
        this.spellNames = new HashMap<String, Spell>();
        this.spellsOrdered = new ArrayList<Spell>();
        this.spellbooks = new HashMap<String, Spellbook>();
        this.incantations = new HashMap<String, Spell>();
        this.getDataFolder().mkdir();
        new File(this.getDataFolder(), "spellbooks").mkdir();
        if (!new File(this.getDataFolder(), "general.yml").exists()) {
            this.saveResource("general.yml", false);
            if (!new File(this.getDataFolder(), "mana.yml").exists()) {
                this.saveResource("mana.yml", false);
            }
            if (!new File(this.getDataFolder(), "spells-command.yml").exists()) {
                this.saveResource("spells-command.yml", false);
            }
            if (!new File(this.getDataFolder(), "spells-regular.yml").exists()) {
                this.saveResource("spells-regular.yml", false);
            }
            if (!new File(this.getDataFolder(), "zones.yml").exists()) {
                this.saveResource("zones.yml", false);
            }
        }
        this.config = new MagicConfig();
        if (!this.config.isLoaded()) {
            MagicSpells.log(Level.SEVERE, "Error in config file, stopping config load");
            return;
        }
        try {
            this.volatileCodeHandle = ManagerVolatile.INSTANCE.constructVolatileCodeHandler();
        }
        catch (Throwable t) {
            MagicSpells.log("Volatile code handler not found, using fallback.");
            this.volatileCodeHandle = new VolatileCodeDisabled();
        }
        String path = "general.";
        String manaPath = "mana.";
        this.debug = this.config.getBoolean(path + "debug", false);
        this.debugNull = this.config.getBoolean(path + "debug-null", true);
        this.debugNumberFormat = this.config.getBoolean(path + "debug-number-format", true);
        this.debugLevel = this.config.getInt(path + "debug-level", 3);
        this.tabCompleteInternalNames = this.config.getBoolean(path + "tab-complete-internal-names", false);
        this.enableErrorLogging = this.config.getBoolean(path + "enable-error-logging", true);
        this.enableProfiling = this.config.getBoolean(path + "enable-profiling", false);
        this.textColor = ChatColor.getByChar((String)this.config.getString(path + "text-color", ChatColor.DARK_AQUA.getChar() + ""));
        this.broadcastRange = this.config.getInt(path + "broadcast-range", 20);
        this.opsHaveAllSpells = this.config.getBoolean(path + "ops-have-all-spells", true);
        this.defaultAllPermsFalse = this.config.getBoolean(path + "default-all-perms-false", false);
        this.ignoreGrantPerms = this.config.getBoolean(path + "ignore-grant-perms", false);
        this.ignoreGrantPermsFakeValue = this.config.getBoolean(path + "ignore-grant-perms-fake-value", true);
        this.ignoreCastPerms = this.config.getBoolean(path + "ignore-cast-perms", false);
        this.enableTempGrantPerms = this.config.getBoolean(path + "enable-tempgrant-perms", true);
        this.separatePlayerSpellsPerWorld = this.config.getBoolean(path + "separate-player-spells-per-world", false);
        this.allowCycleToNoSpell = this.config.getBoolean(path + "allow-cycle-to-no-spell", false);
        this.reverseBowCycleButtons = this.config.getBoolean(path + "reverse-bow-cycle-buttons", false);
        this.bowCycleSpellsSneaking = this.config.getBoolean(path + "bow-cycle-spells-sneaking", false);
        this.alwaysShowMessageOnCycle = this.config.getBoolean(path + "always-show-message-on-cycle", false);
        this.onlyCycleToCastableSpells = this.config.getBoolean(path + "only-cycle-to-castable-spells", true);
        this.spellIconSlot = this.config.getInt(path + "spell-icon-slot", -1);
        this.allowCastWithFist = this.config.getBoolean(path + "allow-cast-with-fist", false);
        this.castWithLeftClick = this.config.getBoolean(path + "cast-with-left-click", true);
        this.castWithRightClick = this.config.getBoolean(path + "cast-with-right-click", false);
        this.cycleSpellsOnOffhandAction = this.config.getBoolean(path + "cycle-spells-with-offhand-action", false);
        this.ignoreDefaultBindings = this.config.getBoolean(path + "ignore-default-bindings", false);
        this.ignoreCastItemEnchants = this.config.getBoolean(path + "ignore-cast-item-enchants", true);
        this.ignoreCastItemData = this.config.getBoolean(path + "ignore-cast-item-data", false);
        this.ignoreCastItemNames = this.config.getBoolean(path + "ignore-cast-item-names", false);
        this.ignoreCastItemAmount = this.config.getBoolean(path + "ignore-cast-item-amount", true);
        this.ignoreCastItemNameColors = this.config.getBoolean(path + "ignore-cast-item-name-colors", false);
        this.ignoreCastItemBreakability = this.config.getBoolean(path + "ignore-cast-item-breakability", true);
        this.ignoreCastItemColor = this.config.getBoolean(path + "ignore-cast-item-color", true);
        this.ignoreCastItemPotionType = this.config.getBoolean(path + "ignore-cast-item-potion-types", true);
        this.ignoreCastItemTitle = this.config.getBoolean(path + "ignore-cast-item-title", true);
        this.ignoreCastItemAuthor = this.config.getBoolean(path + "ignore-cast-item-author", true);
        this.ignoreCastItemLore = this.config.getBoolean(path + "ignore-cast-item-lore", true);
        this.ignoreCastItemCustomModelData = this.config.getBoolean(path + "ignore-cast-item-custom-model-data", true);
        this.ignoreCastItemDurability = Util.getMaterialList(this.config.getStringList(path + "ignore-cast-item-durability", new ArrayList<String>()), ArrayList::new);
        this.checkWorldPvpFlag = this.config.getBoolean(path + "check-world-pvp-flag", true);
        this.checkScoreboardTeams = this.config.getBoolean(path + "check-scoreboard-teams", false);
        this.showStrCostOnMissingReagents = this.config.getBoolean(path + "show-str-cost-on-missing-reagents", true);
        this.losTransparentBlocks = Util.getMaterialList(this.config.getStringList(path + "los-transparent-blocks", new ArrayList<String>()), HashSet::new);
        if (this.losTransparentBlocks.isEmpty()) {
            this.losTransparentBlocks.add(Material.AIR);
        }
        this.globalRadius = this.config.getInt(path + "global-radius", 500);
        this.globalCooldown = this.config.getInt(path + "global-cooldown", 500);
        this.castOnAnimate = this.config.getBoolean(path + "cast-on-animate", false);
        this.useExpBarAsCastTimeBar = this.config.getBoolean(path + "use-exp-bar-as-cast-time-bar", true);
        this.cooldownsPersistThroughReload = this.config.getBoolean(path + "cooldowns-persist-through-reload", true);
        this.entityNames = new HashMap<EntityType, String>();
        if (this.config.contains(path + "entity-names")) {
            Set<String> keys2 = this.config.getSection(path + "entity-names").getKeys(false);
            for (String key : keys2) {
                EntityType entityType = Util.getEntityType(key);
                if (entityType == null) continue;
                this.entityNames.put(entityType, this.config.getString(path + "entity-names." + key, ""));
            }
        }
        this.soundFailOnCooldown = this.config.getString(path + "sound-on-cooldown", null);
        this.soundFailMissingReagents = this.config.getString(path + "sound-missing-reagents", null);
        this.strUnknownSpell = this.config.getString(path + "str-unknown-spell", "You do not know a spell with that name.");
        this.strSpellChange = this.config.getString(path + "str-spell-change", "You are now using the %s spell.");
        this.strSpellChangeEmpty = this.config.getString(path + "str-spell-change-empty", "You are no longer using a spell.");
        this.strOnCooldown = this.config.getString(path + "str-on-cooldown", "That spell is on cooldown (%c seconds remaining).");
        this.strMissingReagents = this.config.getString(path + "str-missing-reagents", "You do not have the reagents for that spell.");
        this.strCantCast = this.config.getString(path + "str-cant-cast", "You can't cast that spell right now.");
        this.strCantBind = this.config.getString(path + "str-cant-bind", "You cannot bind that spell to that item.");
        this.strWrongWorld = this.config.getString(path + "str-wrong-world", "You cannot cast that spell here.");
        this.strConsoleName = this.config.getString(path + "console-name", "Admin");
        this.strXpAutoLearned = this.config.getString(path + "str-xp-auto-learned", "You have learned the %s spell!");
        this.allowAnticheatIntegrations = this.config.getBoolean(path + "allow-anticheat-integrations", false);
        this.enableManaSystem = this.config.getBoolean(manaPath + "enable-mana-system", false);
        this.zoneManager = new NoMagicZoneManager();
        this.buffManager = new BuffManager(this.config.getInt(path + "buff-check-interval", 100));
        this.expBarManager = new ExperienceBarManager();
        this.bossBarManager = new BossBarManager();
        this.attributeManager = new AttributeManager();
        if (CompatBasics.pluginEnabled("Vault")) {
            this.moneyHandler = new MoneyHandler();
        }
        this.lifeLengthTracker = new LifeLengthTracker();
        pm.callEvent((Event)new MagicSpellsLoadingEvent(this));
        MagicSpells.log("Initializing permissions");
        boolean opsIgnoreReagents = this.config.getBoolean(path + "ops-ignore-reagents", true);
        boolean opsIgnoreCooldowns = this.config.getBoolean(path + "ops-ignore-cooldowns", true);
        boolean opsIgnoreCastTimes = this.config.getBoolean(path + "ops-ignore-cast-times", true);
        this.addPermission(pm, "noreagents", opsIgnoreReagents ? PermissionDefault.OP : PermissionDefault.FALSE, "Allows casting without needing reagents");
        this.addPermission(pm, "nocooldown", opsIgnoreCooldowns ? PermissionDefault.OP : PermissionDefault.FALSE, "Allows casting without being affected by cooldowns");
        this.addPermission(pm, "nocasttime", opsIgnoreCastTimes ? PermissionDefault.OP : PermissionDefault.FALSE, "Allows casting without being affected by cast times");
        this.addPermission(pm, "notarget", PermissionDefault.FALSE, "Prevents being targeted by any targeted spells");
        this.addPermission(pm, "silent", PermissionDefault.FALSE, "Prevents cast messages from being broadcast to players");
        HashMap<String, Boolean> permGrantChildren = new HashMap<String, Boolean>();
        HashMap<String, Boolean> permLearnChildren = new HashMap<String, Boolean>();
        HashMap<String, Boolean> permCastChildren = new HashMap<String, Boolean>();
        HashMap<String, Boolean> permTeachChildren = new HashMap<String, Boolean>();
        MagicSpells.log("Loading magic items...");
        this.hideMagicItemTooltips = this.config.getBoolean(path + "hide-magic-items-tooltips", false);
        if (this.hideMagicItemTooltips) {
            MagicSpells.log("... hiding tooltips!");
        }
        MagicItems.getMagicItems().clear();
        String itemStr = "magic-items";
        if (this.config.contains(path + itemStr) && (magicItems = this.config.getKeys(path + itemStr)) != null) {
            for (String key : magicItems) {
                if (this.config.isString(path + itemStr + "." + key)) {
                    String str = this.config.getString(path + itemStr + "." + key, null);
                    if (str == null) continue;
                    MagicItem magicItem = MagicItems.getMagicItemFromString(str);
                    if (magicItem != null) {
                        MagicItems.getMagicItems().put(key, magicItem);
                        continue;
                    }
                    MagicSpells.error("Invalid magic item: " + key + ": " + str);
                    continue;
                }
                if (this.config.isSection(path + itemStr + "." + key)) {
                    ConfigurationSection section = this.config.getSection(path + itemStr + "." + key);
                    if (section == null) continue;
                    MagicItem magicItem = MagicItems.getMagicItemFromSection(section);
                    if (magicItem != null) {
                        MagicItems.getMagicItems().put(key, magicItem);
                        continue;
                    }
                    MagicSpells.error("Invalid magic item: " + key + ": (section)");
                    continue;
                }
                MagicSpells.error("Invalid magic item: " + key);
            }
        }
        MagicSpells.log("..." + MagicItems.getMagicItems().size() + " magic items loaded");
        RecipeHandler.clearRecipes();
        MagicSpells.log("Loading recipes...");
        if (this.config.contains(path + "recipes") && this.config.isSection(path + "recipes")) {
            ConfigurationSection recipeSec = this.config.getSection(path + "recipes");
            for (String recipeKey : recipeSec.getKeys(false)) {
                ConfigurationSection recipe = recipeSec.getConfigurationSection(recipeKey);
                if (recipe == null) continue;
                RecipeHandler.create(recipe);
            }
        }
        MagicSpells.log("..." + RecipeHandler.getRecipes().size() + " recipes loaded");
        MagicSpells.log("Loading spells...");
        this.loadSpells(this.config, pm, permGrantChildren, permLearnChildren, permCastChildren, permTeachChildren);
        MagicSpells.log("...spells loaded: " + this.spells.size());
        if (this.spells.isEmpty()) {
            MagicSpells.error("No spells loaded!");
            return;
        }
        MagicSpells.log("Finalizing perms...");
        this.addPermission(pm, "grant.*", PermissionDefault.FALSE, permGrantChildren);
        this.addPermission(pm, "learn.*", this.defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.TRUE, permLearnChildren);
        this.addPermission(pm, "cast.*", this.defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.TRUE, permCastChildren);
        this.addPermission(pm, "teach.*", this.defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.TRUE, permTeachChildren);
        this.addPermission(pm, "advanced.list", PermissionDefault.FALSE);
        this.addPermission(pm, "advanced.forget", PermissionDefault.FALSE);
        this.addPermission(pm, "advanced.scroll", PermissionDefault.FALSE);
        HashMap<String, Boolean> advancedPermChildren = new HashMap<String, Boolean>();
        advancedPermChildren.put(Perm.ADVANCED_LIST.getNode(), true);
        advancedPermChildren.put(Perm.ADVANCED_FORGET.getNode(), true);
        advancedPermChildren.put(Perm.ADVANCED_SCROLL.getNode(), true);
        this.addPermission(pm, "advanced.*", this.defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.OP, advancedPermChildren);
        this.addPermission(pm, "command.help", PermissionDefault.OP);
        this.addPermission(pm, "command.reload", PermissionDefault.OP);
        this.addPermission(pm, "command.reload.spellbook", PermissionDefault.OP);
        this.addPermission(pm, "command.reload.effectlib", PermissionDefault.OP);
        this.addPermission(pm, "command.resetcd", PermissionDefault.OP);
        this.addPermission(pm, "command.mana.show", PermissionDefault.OP);
        this.addPermission(pm, "command.mana.reset", PermissionDefault.OP);
        this.addPermission(pm, "command.mana.setmax", PermissionDefault.OP);
        this.addPermission(pm, "command.mana.add", PermissionDefault.OP);
        this.addPermission(pm, "command.mana.set", PermissionDefault.OP);
        this.addPermission(pm, "command.mana.updaterank", PermissionDefault.OP);
        this.addPermission(pm, "command.variable.show", PermissionDefault.OP);
        this.addPermission(pm, "command.variable.modify", PermissionDefault.OP);
        this.addPermission(pm, "command.magicitem", PermissionDefault.OP);
        this.addPermission(pm, "command.util.download", PermissionDefault.OP);
        this.addPermission(pm, "command.util.update", PermissionDefault.OP);
        this.addPermission(pm, "command.util.saveskin", PermissionDefault.OP);
        this.addPermission(pm, "command.profilereport", PermissionDefault.OP);
        this.addPermission(pm, "command.debug", PermissionDefault.OP);
        this.addPermission(pm, "command.magicxp", PermissionDefault.OP);
        this.addPermission(pm, "command.cast.power", PermissionDefault.OP);
        this.addPermission(pm, "command.cast.self", PermissionDefault.TRUE);
        this.addPermission(pm, "command.cast.as", PermissionDefault.OP);
        this.addPermission(pm, "command.cast.on", PermissionDefault.OP);
        this.addPermission(pm, "command.cast.at", PermissionDefault.OP);
        MagicSpells.log("...done");
        if (this.config.getBoolean(path + "enable-magic-xp", false)) {
            MagicSpells.log("Loading xp system...");
            this.magicXpHandler = new MagicXpHandler(this, this.config);
            MagicSpells.log("...xp system loaded");
        }
        MagicSpells.log("Initializing spells...");
        for (Spell spell : this.spells.values()) {
            List<String> list;
            this.spellNames.put(Util.decolorize(spell.getName().toLowerCase()), spell);
            String[] aliases = spell.getAliases();
            if (aliases != null) {
                for (String alias : aliases) {
                    String lowercaseAlias = alias.toLowerCase();
                    if (this.spellNames.containsKey(lowercaseAlias)) continue;
                    this.spellNames.put(lowercaseAlias, spell);
                }
            }
            if ((list = spell.getIncantations()) != null && !list.isEmpty()) {
                for (String s : list) {
                    this.incantations.put(s.toLowerCase(), spell);
                }
            }
            spell.initialize();
        }
        MagicSpells.log("...done");
        MagicSpells.log("Loading online player spellbooks...");
        Util.forEachPlayerOnline(p -> this.spellbooks.put(p.getName(), new Spellbook((Player)p, this)));
        MagicSpells.log("...done");
        if (this.cooldownsPersistThroughReload) {
            File file = new File(this.getDataFolder(), "cooldowns.txt");
            Scanner scanner = null;
            if (file.exists()) {
                try {
                    scanner = new Scanner(file);
                    while (scanner.hasNext()) {
                        Spell spell;
                        String[] stringArray;
                        long cooldown;
                        String line = scanner.nextLine();
                        if (line.isEmpty() || (cooldown = Long.parseLong((stringArray = line.split(":"))[2])) <= System.currentTimeMillis() || (spell = MagicSpells.getSpellByInternalName(stringArray[0])) == null) continue;
                        spell.setCooldownManually(UUID.fromString(stringArray[1]), cooldown);
                    }
                }
                catch (Exception e) {
                    e.printStackTrace();
                }
                finally {
                    if (scanner != null) {
                        scanner.close();
                    }
                    file.delete();
                }
            }
            MagicSpells.log("Restored cooldowns");
        }
        if (this.enableManaSystem) {
            MagicSpells.log("Enabling mana system...");
            this.manaHandler = new ManaSystem(this.config);
            MagicSpells.log("...done");
        }
        this.zoneManager.load(this.config);
        MagicSpells.log("Loading cast listeners...");
        MagicSpells.registerEvents(new MagicPlayerListener(this));
        MagicSpells.registerEvents(new MagicSpellListener(this));
        MagicSpells.registerEvents(new CastListener(this));
        if (!this.incantations.isEmpty()) {
            MagicSpells.registerEvents(new MagicChatListener(this));
        }
        if ((rightClickListener = new RightClickListener(this)).hasRightClickCastItems()) {
            MagicSpells.registerEvents(rightClickListener);
        }
        if ((consumeListener = new ConsumeListener(this)).hasConsumeCastItems()) {
            MagicSpells.registerEvents(consumeListener);
        }
        if (this.config.getBoolean(path + "enable-dance-casting", true)) {
            new DanceCastListener(this, this.config);
        }
        MagicSpells.log("...done");
        if (this.config.getBoolean(path + "enable-logging", false)) {
            this.magicLogger = new MagicLogger(this);
        }
        this.commandManager.enableUnstableAPI("help");
        this.commandManager.registerCommand(new MagicCommand());
        CommandHelpFilter.mapPerms();
        if (this.enableProfiling) {
            this.profilingTotalTime = new HashMap<String, Long>();
            this.profilingRuns = new HashMap<String, Integer>();
        }
        CompatBasics.setupExemptionAssistant();
        Bukkit.getScheduler().runTaskLater((Plugin)this, this::loadExternalData, 1L);
    }

    private void loadExternalData() {
        PluginManager pm = plugin.getServer().getPluginManager();
        MagicSpells.log("Loading external data...");
        this.loadVariables(pm);
        this.loadSpellEffects(pm);
        this.loadConditions(pm);
        this.loadPassiveListeners(pm);
        MagicSpells.log("...done");
        pm.callEvent((Event)new MagicSpellsLoadedEvent(this));
        MagicSpells.log("MagicSpells loading complete!");
    }

    private void loadVariables(PluginManager pm) {
        MagicSpells.log("Loading variables...");
        String path = "general.";
        ConfigurationSection varSec = null;
        if (this.config.contains(path + "variables") && this.config.isSection(path + "variables")) {
            varSec = this.config.getSection(path + "variables");
        }
        this.variableManager = new VariableManager();
        pm.callEvent((Event)new VariablesLoadingEvent(plugin, this.variableManager));
        this.variableManager.loadVariables(varSec);
        this.spells.values().forEach(Spell::initializeVariables);
        if (!this.variableManager.getVariables().isEmpty()) {
            MagicSpells.registerEvents(new VariableListener());
        }
        MagicSpells.log("...variable meta types loaded: " + this.variableManager.getMetaVariables().size());
        MagicSpells.log("...variable types loaded: " + this.variableManager.getVariableTypes().size());
        MagicSpells.log("...variables loaded: " + (this.variableManager.getVariables().size() - this.variableManager.getMetaVariables().size()));
    }

    private void loadSpellEffects(PluginManager pm) {
        MagicSpells.log("Loading spell effect types...");
        this.spellEffectManager = new SpellEffectManager();
        pm.callEvent((Event)new SpellEffectsLoadingEvent(plugin, this.spellEffectManager));
        this.spells.values().forEach(Spell::initializeSpellEffects);
        MagicSpells.log("...spell effect types loaded: " + this.spellEffectManager.getSpellEffects().size());
    }

    private void loadConditions(PluginManager pm) {
        MagicSpells.log("Loading conditions...");
        this.conditionManager = new ConditionManager();
        pm.callEvent((Event)new ConditionsLoadingEvent(plugin, this.conditionManager));
        for (Spell spell : this.spells.values()) {
            spell.initializeModifiers();
        }
        if (this.enableManaSystem) {
            this.manaHandler.initialize();
            Util.forEachPlayerOnline(p -> this.manaHandler.createManaBar((Player)p));
        }
        ModifierSet.initializeModifierListeners();
        MagicSpells.log("...conditions loaded: " + this.conditionManager.getConditions().size());
    }

    private void loadPassiveListeners(PluginManager pm) {
        MagicSpells.log("Loading passive listeners...");
        this.passiveManager = new PassiveManager();
        pm.callEvent((Event)new PassiveListenersLoadingEvent(plugin, this.passiveManager));
        for (Spell spell : this.spells.values()) {
            if (!(spell instanceof PassiveSpell)) continue;
            ((PassiveSpell)spell).initializeListeners();
        }
        MagicSpells.log("...passive listeners loaded: " + this.passiveManager.getListeners().size());
    }

    private void loadSpells(MagicConfig config, PluginManager pm, Map<String, Boolean> permGrantChildren, Map<String, Boolean> permLearnChildren, Map<String, Boolean> permCastChildren, Map<String, Boolean> permTeachChildren) {
        long startTimePre = System.currentTimeMillis();
        for (File directoryFile : Objects.requireNonNull(this.getDataFolder().listFiles(CLASS_DIRECTORY_FILTER))) {
            if (!directoryFile.isDirectory()) continue;
            classLoaders.add(this.createSpellClassLoader(directoryFile));
        }
        classLoaders.add(this.createSpellClassLoader(this.getDataFolder()));
        Set<String> spellKeys = config.getSpellKeys();
        if (spellKeys == null) {
            return;
        }
        HashMap<String, Constructor<Spell>> constructors = new HashMap<String, Constructor<Spell>>();
        for (String spellName : spellKeys) {
            Spell spell;
            Constructor<Spell> constructor;
            if (!config.getBoolean("spells." + spellName + ".enabled", true)) continue;
            long startTime = System.currentTimeMillis();
            String className = "";
            if (config.contains("spells." + spellName + ".spell-class")) {
                className = config.getString("spells." + spellName + ".spell-class", "");
            }
            if (className == null || className.isEmpty()) {
                MagicSpells.error("Spell '" + spellName + "' does not have a spell-class property");
                continue;
            }
            if (className.startsWith(".")) {
                className = "com.nisovin.magicspells.spells" + className;
            }
            if ((constructor = (Constructor<Spell>)constructors.get(className)) == null) {
                for (ClassLoader cl : classLoaders) {
                    Class<? extends Spell> spellClass;
                    try {
                        spellClass = cl.loadClass(className).asSubclass(Spell.class);
                    }
                    catch (ClassNotFoundException e) {
                        continue;
                    }
                    try {
                        constructor = (Constructor<Spell>)(Constructor<?>)spellClass.getConstructor(MagicConfig.class, String.class);
                    }
                    catch (NoSuchMethodException e) {
                        continue;
                    }
                    constructor.setAccessible(true);
                    constructors.put(className, constructor);
                }
            }
            if ((constructor = (Constructor)constructors.get(className)) == null) {
                MagicSpells.error("Unable to load spell " + spellName + " (missing/malformed class " + className + ')');
                continue;
            }
            try {
                spell = (Spell)constructor.newInstance(config, spellName);
            }
            catch (Exception e) {
                MagicSpells.error("Unable to load spell " + spellName + " (general error)");
                e.printStackTrace();
                continue;
            }
            this.spells.put(spellName.toLowerCase(), spell);
            this.spellsOrdered.add(spell);
            if (!spell.isHelperSpell()) {
                String permName = spell.getPermissionName();
                if (!spell.isAlwaysGranted()) {
                    this.addSpellPermission(pm, "grant." + permName, PermissionDefault.FALSE);
                    permGrantChildren.put(Perm.GRANT.getNode() + permName, true);
                }
                this.addSpellPermission(pm, "learn." + permName, this.defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.TRUE);
                this.addSpellPermission(pm, "cast." + permName, this.defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.TRUE);
                this.addSpellPermission(pm, "teach." + permName, this.defaultAllPermsFalse ? PermissionDefault.FALSE : PermissionDefault.TRUE);
                if (this.enableTempGrantPerms) {
                    this.addSpellPermission(pm, "tempgrant." + permName, PermissionDefault.FALSE);
                }
                permLearnChildren.put(Perm.LEARN.getNode() + permName, true);
                permCastChildren.put(Perm.CAST.getNode() + permName, true);
                permTeachChildren.put(Perm.TEACH.getNode() + permName, true);
            }
            MagicSpells.debug(2, "Loaded spell: " + spellName);
            long elapsed = System.currentTimeMillis() - startTime;
            if (elapsed <= 50L) continue;
            this.getLogger().warning("LONG SPELL LOAD TIME: " + spellName + ": " + elapsed + "ms");
        }
        this.flushSpellPermissions(pm);
        long finalElapsed = System.currentTimeMillis() - startTimePre;
        if (this.lastReloadTime != 0L) {
            this.getLogger().warning("Loaded in " + finalElapsed + "ms (previously " + this.lastReloadTime + " ms)");
        }
        this.getLogger().warning("Need help? Check out our discord: discord.gg/6bYqnNy");
        this.lastReloadTime = finalElapsed;
    }

    public ClassLoader createSpellClassLoader(List<File> jarList, File dataFolder) {
        URL[] urls = new URL[jarList.size() + 1];
        URLClassLoader cl = null;
        try {
            urls[0] = dataFolder.toURI().toURL();
            for (int i = 1; i <= jarList.size(); ++i) {
                urls[i] = jarList.get(i - 1).toURI().toURL();
            }
            cl = new URLClassLoader(urls, this.getClassLoader());
        }
        catch (MalformedURLException e) {
            e.printStackTrace();
        }
        return cl;
    }

    public ClassLoader createSpellClassLoader(File dataFolder) {
        ArrayList<File> jarList = new ArrayList<File>();
        for (File file : Objects.requireNonNull(dataFolder.listFiles())) {
            if (!file.getName().endsWith(".jar")) continue;
            jarList.add(file);
        }
        return this.createSpellClassLoader(jarList, dataFolder);
    }

    private void addPermission(PluginManager pm, String perm, PermissionDefault permDefault) {
        this.addPermission(pm, perm, permDefault, null, null);
    }

    private void addPermission(PluginManager pm, String perm, PermissionDefault permDefault, String description) {
        this.addPermission(pm, perm, permDefault, null, description);
    }

    private void addPermission(PluginManager pm, String perm, PermissionDefault permDefault, Map<String, Boolean> children) {
        this.addPermission(pm, perm, permDefault, children, null);
    }

    private void addPermission(PluginManager pm, String perm, PermissionDefault permDefault, Map<String, Boolean> children, String description) {
        if (pm.getPermission("magicspells." + perm) == null) {
            if (description == null) {
                pm.addPermission(new Permission("magicspells." + perm, permDefault, children));
            } else {
                pm.addPermission(new Permission("magicspells." + perm, description, permDefault, children));
            }
        }
    }

    private void addSpellPermission(PluginManager pm, String perm, PermissionDefault permDefault) {
        String permissionName = "magicspells." + perm;
        if (pm.getPermission(permissionName) != null) {
            return;
        }
        if (pm instanceof SimplePluginManager) {
            ((SimplePluginManager)pm).addPermission(new Permission(permissionName, permDefault), false);
            return;
        }
        pm.addPermission(new Permission(permissionName, permDefault));
    }

    private void flushSpellPermissions(PluginManager pm) {
        if (pm instanceof SimplePluginManager) {
            ((SimplePluginManager)pm).dirtyPermissibles();
        }
    }

    public static void setupEffectlib() {
        if (MagicSpells.plugin.effectManager != null) {
            return;
        }
        MagicSpells.plugin.effectManager = new EffectManager((Plugin)plugin);
        MagicSpells.plugin.effectManager.enableDebug(MagicSpells.plugin.debug);
    }

    public static void disposeEffectlib() {
        if (MagicSpells.plugin.effectManager == null) {
            return;
        }
        MagicSpells.plugin.effectManager.cancel(true);
        MagicSpells.plugin.effectManager.dispose();
        MagicSpells.plugin.effectManager = null;
    }

    public static MagicSpells getInstance() {
        return plugin;
    }

    public static void runWithMmoItemsDamageBypass(LivingEntity target, Runnable damage) {
        boolean alreadyBypassed = target.hasMetadata(MMOITEMS_DAMAGE_BYPASS_METADATA);
        if (!alreadyBypassed) {
            target.setMetadata(MMOITEMS_DAMAGE_BYPASS_METADATA, new FixedMetadataValue((Plugin)plugin, (Object)true));
        }
        try {
            damage.run();
        }
        finally {
            if (!alreadyBypassed) {
                target.removeMetadata(MMOITEMS_DAMAGE_BYPASS_METADATA, (Plugin)plugin);
            }
        }
    }

    public static Collection<Spell> spells() {
        return MagicSpells.plugin.spells.values();
    }

    public static Spell getSpellByInternalName(String spellName) {
        return MagicSpells.plugin.spells.get(spellName.toLowerCase());
    }

    public static Spell getSpellByInGameName(String spellName) {
        return MagicSpells.plugin.spellNames.get(spellName.toLowerCase());
    }

    public static Spellbook getSpellbook(Player player) {
        return MagicSpells.plugin.spellbooks.computeIfAbsent(player.getName(), playerName -> new Spellbook(player, plugin));
    }

    public static ChatColor getTextColor() {
        return MagicSpells.plugin.textColor;
    }

    public static Set<Material> getTransparentBlocks() {
        return MagicSpells.plugin.losTransparentBlocks;
    }

    public static Map<EntityType, String> getEntityNames() {
        return MagicSpells.plugin.entityNames;
    }

    public static boolean ignoreCastItemDurability(Material type) {
        return MagicSpells.plugin.ignoreCastItemDurability == null || !MagicSpells.plugin.ignoreCastItemDurability.contains(type);
    }

    public static boolean ignoreCastItemEnchants() {
        return !MagicSpells.plugin.ignoreCastItemEnchants;
    }

    public static boolean ignoreCastItemAmount() {
        return !MagicSpells.plugin.ignoreCastItemAmount;
    }

    public static boolean ignoreCastItemBreakability() {
        return !MagicSpells.plugin.ignoreCastItemBreakability;
    }

    public static boolean ignoreCastItemColor() {
        return !MagicSpells.plugin.ignoreCastItemColor;
    }

    public static boolean ignoreCastItemPotionType() {
        return !MagicSpells.plugin.ignoreCastItemPotionType;
    }

    public static boolean ignoreCastItemTitle() {
        return !MagicSpells.plugin.ignoreCastItemTitle;
    }

    public static boolean ignoreCastItemAuthor() {
        return !MagicSpells.plugin.ignoreCastItemAuthor;
    }

    public static boolean ignoreCastItemLore() {
        return !MagicSpells.plugin.ignoreCastItemLore;
    }

    public static boolean ignoreCastItemCustomModelData() {
        return !MagicSpells.plugin.ignoreCastItemCustomModelData;
    }

    public static boolean ignoreCastItemNames() {
        return !MagicSpells.plugin.ignoreCastItemNames;
    }

    public static boolean ignoreCastItemData() {
        return !MagicSpells.plugin.ignoreCastItemData;
    }

    public static boolean ignoreCastItemNameColors() {
        return MagicSpells.plugin.ignoreCastItemNameColors;
    }

    public static boolean showStrCostOnMissingReagents() {
        return MagicSpells.plugin.showStrCostOnMissingReagents;
    }

    public static boolean hideMagicItemTooltips() {
        return MagicSpells.plugin.hideMagicItemTooltips;
    }

    public static boolean isManaSystemEnabled() {
        return MagicSpells.plugin.enableManaSystem;
    }

    public static boolean isDebug() {
        return MagicSpells.plugin.debug;
    }

    public static boolean isDebugNull() {
        return MagicSpells.plugin.debugNull;
    }

    public static boolean isDebugNumberFormat() {
        return MagicSpells.plugin.debugNumberFormat;
    }

    public static boolean areBowCycleButtonsReversed() {
        return MagicSpells.plugin.reverseBowCycleButtons;
    }

    public static boolean canBowCycleSpellsSneaking() {
        return MagicSpells.plugin.bowCycleSpellsSneaking;
    }

    public static boolean tabCompleteInternalNames() {
        return MagicSpells.plugin.tabCompleteInternalNames;
    }

    public static boolean isCastingOnAnimate() {
        return MagicSpells.plugin.castOnAnimate;
    }

    public static boolean isCyclingSpellsOnOffhandAction() {
        return MagicSpells.plugin.cycleSpellsOnOffhandAction;
    }

    public static boolean canCastWithFist() {
        return MagicSpells.plugin.allowCastWithFist;
    }

    public static boolean arePlayerSpellsSeparatedPerWorld() {
        return MagicSpells.plugin.separatePlayerSpellsPerWorld;
    }

    public static int getSpellIconSlot() {
        return MagicSpells.plugin.spellIconSlot;
    }

    public static int getGlobalRadius() {
        return MagicSpells.plugin.globalRadius;
    }

    public static int getGlobalCooldown() {
        return MagicSpells.plugin.globalCooldown;
    }

    public static String getStrSpellUsage() {
        return MagicSpells.plugin.strSpellChange;
    }

    public static String getStrUnknownSpell() {
        return MagicSpells.plugin.strUnknownSpell;
    }

    public static void setDebug(boolean debug) {
        MagicSpells.plugin.debug = debug;
    }

    public static NoMagicZoneManager getNoMagicZoneManager() {
        return MagicSpells.plugin.zoneManager;
    }

    public static BuffManager getBuffManager() {
        return MagicSpells.plugin.buffManager;
    }

    public static ManaHandler getManaHandler() {
        return MagicSpells.plugin.manaHandler;
    }

    public static VolatileCodeHandle getVolatileCodeHandler() {
        return MagicSpells.plugin.volatileCodeHandle;
    }

    public static ExperienceBarManager getExpBarManager() {
        return MagicSpells.plugin.expBarManager;
    }

    public static BossBarManager getBossBarManager() {
        return MagicSpells.plugin.bossBarManager;
    }

    public static AttributeManager getAttributeManager() {
        return MagicSpells.plugin.attributeManager;
    }

    public static ConditionManager getConditionManager() {
        return MagicSpells.plugin.conditionManager;
    }

    public static PassiveManager getPassiveManager() {
        return MagicSpells.plugin.passiveManager;
    }

    public static SpellEffectManager getSpellEffectManager() {
        return MagicSpells.plugin.spellEffectManager;
    }

    public static MoneyHandler getMoneyHandler() {
        return MagicSpells.plugin.moneyHandler;
    }

    public static MagicXpHandler getMagicXpHandler() {
        return MagicSpells.plugin.magicXpHandler;
    }

    public static VariableManager getVariableManager() {
        return MagicSpells.plugin.variableManager;
    }

    public static LifeLengthTracker getLifeLengthTracker() {
        return MagicSpells.plugin.lifeLengthTracker;
    }

    public static Map<String, Spellbook> getSpellbooks() {
        return MagicSpells.plugin.spellbooks;
    }

    public static Map<String, Spell> getSpells() {
        return MagicSpells.plugin.spells;
    }

    public static List<Spell> getSpellsOrdered() {
        return MagicSpells.plugin.spellsOrdered;
    }

    public static Map<String, Spell> getSpellNames() {
        return MagicSpells.plugin.spellNames;
    }

    public static Map<String, Spell> getIncantations() {
        return MagicSpells.plugin.incantations;
    }

    public static Map<String, Long> getProfilingTotalTime() {
        return MagicSpells.plugin.profilingTotalTime;
    }

    public static Map<String, Integer> getProfilingRuns() {
        return MagicSpells.plugin.profilingRuns;
    }

    public static EffectManager getEffectManager() {
        return MagicSpells.plugin.effectManager;
    }

    public static PaperCommandManager getCommandManager() {
        return MagicSpells.plugin.commandManager;
    }

    public static void setManaHandler(ManaHandler handler) {
        MagicSpells.plugin.manaHandler.turnOff();
        MagicSpells.plugin.manaHandler = handler;
    }

    public static String formatMessage(String message, String ... replacements) {
        if (message == null || replacements == null || replacements.length == 0) {
            return message;
        }
        String msg = message;
        for (int i = 0; i < replacements.length; i += 2) {
            if (replacements[i] == null) continue;
            msg = replacements[i + 1] != null ? msg.replace(replacements[i], replacements[i + 1]) : msg.replace(replacements[i], "");
        }
        return msg;
    }

    public static void sendMessageAndFormat(Player player, String message, String ... replacements) {
        MagicSpells.sendMessageAndFormat(message, (LivingEntity)player, null, replacements);
    }

    public static void sendMessageAndFormat(String message, LivingEntity livingEntity, String[] args2, String ... replacements) {
        if (!(livingEntity instanceof Player)) {
            return;
        }
        if (message == null || message.isEmpty()) {
            return;
        }
        message = MagicSpells.doArgumentAndVariableSubstitution(message, (Player)livingEntity, args2);
        message = MagicSpells.formatMessage(message, replacements);
        for (String msg : message.split("\n")) {
            if (msg.isEmpty()) continue;
            livingEntity.sendMessage(Util.colorize(MagicSpells.getTextColor() + msg));
        }
    }

    public static void sendMessage(Player player, String message) {
        MagicSpells.sendMessageAndFormat(message, (LivingEntity)player, null, new String[0]);
    }

    public static void sendMessage(String message, LivingEntity livingEntity, String[] args2) {
        MagicSpells.sendMessageAndFormat(message, livingEntity, args2, new String[0]);
    }

    public static String doSubjectVariableReplacements(Player player, String string) {
        if (string == null || string.isEmpty() || MagicSpells.plugin.variableManager == null) {
            return string;
        }
        Matcher matcher = chatVarMatchPattern.matcher(string);
        StringBuffer buf = new StringBuffer();
        while (matcher.find()) {
            String value;
            String varName = matcher.group(1);
            String place = matcher.group(2);
            if (place != null) {
                double amount = MagicSpells.plugin.variableManager.getValue(varName, player);
                value = TxtUtil.getStringNumber(amount, Integer.parseInt(place));
            } else {
                value = MagicSpells.plugin.variableManager.getStringValue(varName, player);
            }
            matcher.appendReplacement(buf, TxtUtil.escapeMatcher(value));
        }
        return matcher.appendTail(buf).toString();
    }

    public static String doVariableReplacements(Player player, String string) {
        if ((string = MagicSpells.doSubjectVariableReplacements(player, string)) == null || string.isEmpty() || MagicSpells.plugin.variableManager == null) {
            return string;
        }
        Matcher matcher = chatPlayerVarMatchPattern.matcher(string);
        StringBuffer buf = new StringBuffer();
        while (matcher.find()) {
            String value;
            String variableOwnerName = matcher.group(1);
            String varName = matcher.group(2);
            String place = matcher.group(3);
            if (place != null) {
                double amount = MagicSpells.plugin.variableManager.getValue(varName, variableOwnerName);
                value = TxtUtil.getStringNumber(amount, Integer.parseInt(place));
            } else {
                value = MagicSpells.plugin.variableManager.getStringValue(varName, variableOwnerName);
            }
            matcher.appendReplacement(buf, TxtUtil.escapeMatcher(value));
        }
        return matcher.appendTail(buf).toString();
    }

    public static String doTargetedVariableReplacements(Player caster, Player target, String string) {
        if (string == null || string.isEmpty() || MagicSpells.plugin.variableManager == null) {
            return string;
        }
        Matcher matcher = chatTargetedVarMatchPattern.matcher(string);
        StringBuffer buf = new StringBuffer();
        while (matcher.find()) {
            String value;
            Player varOwner;
            Player player = varOwner = matcher.group(1).equalsIgnoreCase("targetvar") ? target : caster;
            if (varOwner == null) continue;
            String varName = matcher.group(2);
            String place = matcher.group(3);
            if (place != null) {
                double amount = MagicSpells.plugin.variableManager.getValue(varName, varOwner);
                value = TxtUtil.getStringNumber(amount, Integer.parseInt(place));
            } else {
                value = MagicSpells.plugin.variableManager.getStringValue(varName, varOwner);
            }
            matcher.appendReplacement(buf, TxtUtil.escapeMatcher(value));
        }
        return matcher.appendTail(buf).toString();
    }

    public static String doArgumentSubstitution(String string, String[] args2) {
        if (string == null || string.isEmpty()) {
            return string;
        }
        Matcher matcher = argumentSubstitutionPattern.matcher(string);
        StringBuffer buf = new StringBuffer();
        while (matcher.find()) {
            int argIndex = Integer.parseInt(matcher.group(1)) - 1;
            String newValue = matcher.group(2);
            if (args2 != null && argIndex >= 0 && argIndex < args2.length) {
                newValue = args2[argIndex];
            }
            matcher.appendReplacement(buf, TxtUtil.escapeMatcher(newValue));
        }
        return matcher.appendTail(buf).toString();
    }

    public static String doArgumentAndVariableSubstitution(String string, Player player, String[] args2) {
        return MagicSpells.doVariableReplacements(player, MagicSpells.doArgumentSubstitution(string, args2));
    }

    public static void registerEvents(Listener listener) {
        MagicSpells.registerEvents(listener, EventPriority.NORMAL);
    }

    public static void registerEvents(final Listener listener, EventPriority customPriority) {
        Method[] methods;
        if (customPriority == null) {
            customPriority = EventPriority.NORMAL;
        }
        try {
            methods = listener.getClass().getDeclaredMethods();
        }
        catch (NoClassDefFoundError e) {
            DebugHandler.debugNoClassDefFoundError(e);
            return;
        }
        for (final Method method : methods) {
            Class<?> checkClass;
            EventHandler eh = method.getAnnotation(EventHandler.class);
            if (eh == null) continue;
            EventPriority priority = eh.priority();
            if (MagicSpells.hasAnnotation(method)) {
                priority = customPriority;
            }
            if (!Event.class.isAssignableFrom(checkClass = method.getParameterTypes()[0]) || method.getParameterTypes().length != 1) {
                plugin.getLogger().severe("Wrong method arguments used for event type registered");
                continue;
            }
            final Class<? extends Event> eventClass = checkClass.asSubclass(Event.class);
            method.setAccessible(true);
            EventExecutor executor = new EventExecutor(){
                final String eventKey;
                {
                    this.eventKey = MagicSpells.plugin.enableProfiling ? "Event:" + listener.getClass().getName().replace("com.nisovin.magicspells.", "") + '.' + method.getName() + '(' + eventClass.getSimpleName() + ')' : null;
                }

                public void execute(Listener listener2, Event event) {
                    try {
                        if (!eventClass.isAssignableFrom(event.getClass())) {
                            return;
                        }
                        long start = System.nanoTime();
                        method.invoke((Object)listener2, event);
                        if (MagicSpells.plugin.enableProfiling) {
                            Long total = (Long)plugin.profilingTotalTime.get(this.eventKey);
                            if (total == null) {
                                total = 0L;
                            }
                            total = total + (System.nanoTime() - start);
                            plugin.profilingTotalTime.put(this.eventKey, total);
                            Integer runs = (Integer)plugin.profilingRuns.get(this.eventKey);
                            if (runs == null) {
                                runs = 0;
                            }
                            runs = runs + 1;
                            plugin.profilingRuns.put(this.eventKey, runs);
                        }
                    }
                    catch (Exception ex) {
                        MagicSpells.handleException(ex);
                    }
                }
            };
            plugin.getServer().getPluginManager().registerEvent(eventClass, listener, priority, executor, (Plugin)plugin, eh.ignoreCancelled());
        }
    }

    private static boolean hasAnnotation(Method m) {
        return m.getAnnotation(OverridePriority.class) != null;
    }

    public static int scheduleDelayedTask(Runnable task, int delay) {
        return Bukkit.getScheduler().scheduleSyncDelayedTask((Plugin)plugin, !MagicSpells.plugin.enableErrorLogging ? task : () -> {
            try {
                task.run();
            }
            catch (Exception e) {
                MagicSpells.handleException(e);
            }
        }, (long)delay);
    }

    public static int scheduleRepeatingTask(Runnable task, int delay, int interval) {
        return Bukkit.getScheduler().scheduleSyncRepeatingTask((Plugin)plugin, !MagicSpells.plugin.enableErrorLogging ? task : () -> {
            try {
                task.run();
            }
            catch (Exception e) {
                MagicSpells.handleException(e);
            }
        }, (long)delay, (long)interval);
    }

    public static void cancelTask(int taskId) {
        Bukkit.getScheduler().cancelTask(taskId);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void handleException(Exception ex) {
        if (MagicSpells.plugin.enableErrorLogging) {
            plugin.getLogger().severe("AN EXCEPTION HAS OCCURED:");
            File folder = new File(plugin.getDataFolder(), "errors");
            if (!folder.exists()) {
                folder.mkdir();
            }
            try (PrintWriter writer = new PrintWriter(new File(folder, System.currentTimeMillis() + ".txt"))){
                for (Throwable t = ex; t != null; t = t.getCause()) {
                    plugin.getLogger().severe("    " + t.getMessage() + " (" + t.getClass().getName() + ')');
                    t.printStackTrace(writer);
                    writer.println();
                }
                plugin.getLogger().severe("This error has been saved in the errors folder");
                writer.println("Server version: " + Bukkit.getServer().getVersion());
                writer.println("MagicSpells version: " + plugin.getDescription().getVersion());
                writer.println("Error log date: " + new Date());
            }
            catch (IOException error) {
                error.printStackTrace();
            }
        } else {
            ex.printStackTrace();
        }
    }

    public static void profilingReport() {
        if (MagicSpells.plugin.profilingTotalTime == null) {
            return;
        }
        if (MagicSpells.plugin.profilingRuns == null) {
            return;
        }
        try (PrintWriter writer = new PrintWriter(new File(plugin.getDataFolder(), "profiling_report_" + System.currentTimeMillis() + ".txt"));){
            long totalTime = 0L;
            writer.println("Key\tRuns\tAvg\tTotal");
            for (String key : MagicSpells.plugin.profilingTotalTime.keySet()) {
                long time = MagicSpells.plugin.profilingTotalTime.get(key);
                int runs = MagicSpells.plugin.profilingRuns.get(key);
                totalTime += time;
                writer.println(key + '\t' + runs + '\t' + (float)(time / (long)runs) / 1000000.0f + "ms\t" + (float)time / 1000000.0f + "ms");
            }
            writer.println();
            writer.println("TOTAL TIME: " + (float)totalTime / 1000000.0f + "ms");
        }
        catch (Exception ex) {
            MagicSpells.error("Failed to save profiling report");
            MagicSpells.handleException(ex);
        }
        MagicSpells.plugin.profilingTotalTime.clear();
        MagicSpells.plugin.profilingRuns.clear();
    }

    public static void debug(String message) {
        MagicSpells.debug(2, message);
    }

    public static void debug(int level, String message) {
        if (MagicSpells.plugin.debug && level <= MagicSpells.plugin.debugLevel) {
            MagicSpells.log(Level.INFO, message);
        }
    }

    public static void log(String message) {
        MagicSpells.log(Level.INFO, message);
    }

    public static void error(String message) {
        MagicSpells.log(Level.WARNING, message);
    }

    public static void log(Level level, String message) {
        plugin.getLogger().log(level, message);
    }

    public static boolean profilingEnabled() {
        return MagicSpells.plugin.enableProfiling;
    }

    public static void addProfile(String key, long time) {
        if (!MagicSpells.plugin.enableProfiling) {
            return;
        }
        Long total = MagicSpells.plugin.profilingTotalTime.get(key);
        if (total == null) {
            total = 0L;
        }
        total = total + time;
        MagicSpells.plugin.profilingTotalTime.put(key, total);
        Integer runs = MagicSpells.plugin.profilingRuns.get(key);
        if (runs == null) {
            runs = 0;
        }
        runs = runs + 1;
        MagicSpells.plugin.profilingRuns.put(key, runs);
    }

    public static boolean teachSpell(Player player, String spellName) {
        Spell spell = MagicSpells.plugin.spellNames.get(spellName.toLowerCase());
        if (spell == null && (spell = MagicSpells.plugin.spells.get(spellName.toLowerCase())) == null) {
            return false;
        }
        Spellbook spellbook = MagicSpells.getSpellbook(player);
        if (spellbook == null || spellbook.hasSpell(spell) || !spellbook.canLearn(spell)) {
            return false;
        }
        SpellLearnEvent event = new SpellLearnEvent(spell, player, SpellLearnEvent.LearnSource.OTHER, null);
        EventUtil.call(event);
        if (event.isCancelled()) {
            return false;
        }
        spellbook.addSpell(spell);
        spellbook.save();
        return true;
    }

    public void unload() {
        for (Spell spell : this.spells.values()) {
            spell.turnOff();
        }
        for (SpellAnimation animation : SpellAnimation.getAnimations()) {
            animation.stop(false);
        }
        SpellAnimation.getAnimations().clear();
        if (this.cooldownsPersistThroughReload) {
            File file = new File(this.getDataFolder(), "cooldowns.txt");
            if (file.exists()) {
                file.delete();
            }
            try {
                FileWriter writer = new FileWriter(file);
                for (Spell spell : this.spells.values()) {
                    Map<UUID, Long> cooldowns = spell.getCooldowns();
                    for (UUID id : cooldowns.keySet()) {
                        long cooldown = cooldowns.get(id);
                        if (cooldown <= System.currentTimeMillis()) continue;
                        writer.append(spell.getInternalName()).append(String.valueOf(':')).append(id.toString()).append(String.valueOf(':')).append(String.valueOf(cooldown)).append(String.valueOf('\n'));
                    }
                }
                writer.close();
            }
            catch (IOException e) {
                e.printStackTrace();
                file.delete();
            }
        }
        if (this.buffManager != null) {
            this.buffManager.turnOff();
            this.buffManager = null;
        }
        this.spells.clear();
        this.spells = null;
        this.spellNames.clear();
        this.spellNames = null;
        this.spellsOrdered.clear();
        this.spellsOrdered = null;
        this.spellbooks.clear();
        this.spellbooks = null;
        this.incantations.clear();
        this.incantations = null;
        this.entityNames.clear();
        this.entityNames = null;
        this.losTransparentBlocks.clear();
        this.losTransparentBlocks = null;
        this.ignoreCastItemDurability.clear();
        this.ignoreCastItemDurability = null;
        if (this.profilingRuns != null) {
            this.profilingRuns.clear();
            this.profilingRuns = null;
        }
        if (this.profilingTotalTime != null) {
            this.profilingTotalTime.clear();
            this.profilingTotalTime = null;
        }
        if (this.magicXpHandler != null) {
            this.magicXpHandler.saveAll();
            this.magicXpHandler = null;
        }
        if (this.manaHandler != null) {
            this.manaHandler.turnOff();
            this.manaHandler = null;
        }
        if (this.zoneManager != null) {
            this.zoneManager.turnOff();
            this.zoneManager = null;
        }
        if (this.magicLogger != null) {
            this.magicLogger.disable();
            this.magicLogger = null;
        }
        if (this.variableManager != null) {
            this.variableManager.disable();
            this.variableManager = null;
        }
        if (this.bossBarManager != null) {
            this.bossBarManager.turnOff();
            this.bossBarManager = null;
        }
        if (this.volatileCodeHandle != null) {
            this.volatileCodeHandle = null;
        }
        this.config = null;
        this.strCantCast = null;
        this.strCantBind = null;
        this.moneyHandler = null;
        this.expBarManager = null;
        this.strOnCooldown = null;
        this.strWrongWorld = null;
        this.strSpellChange = null;
        this.strConsoleName = null;
        this.strUnknownSpell = null;
        this.strXpAutoLearned = null;
        this.lifeLengthTracker = null;
        this.strMissingReagents = null;
        this.strSpellChangeEmpty = null;
        this.soundFailOnCooldown = null;
        this.soundFailMissingReagents = null;
        PluginManager pm = this.getServer().getPluginManager();
        pm.removePermission("magicspells.grant.*");
        pm.removePermission("magicspells.cast.*");
        pm.removePermission("magicspells.learn.*");
        pm.removePermission("magicspells.teach.*");
        HandlerList.unregisterAll((Plugin)this);
        Bukkit.getScheduler().cancelTasks((Plugin)this);
        ModifierSet.unload();
        PromptType.unloadDestructPromptData();
        CompatBasics.destructExemptionAssistant();
        classLoaders.clear();
        this.effectManager.dispose();
        this.effectManager = null;
        plugin = null;
    }

    public void onDisable() {
        this.unload();
    }

    public ClassLoader getPluginClassLoader() {
        return this.getClassLoader();
    }

    public MagicConfig getMagicConfig() {
        return this.config;
    }

    static {
        CLASS_DIRECTORY_FILTER = (dir, name) -> name.startsWith("classes");
        classLoaders = new ArrayList<ClassLoader>();
        NULL_ARGS = null;
        chatVarMatchPattern = Pattern.compile("%var:(\\w+)(?::(\\d+))?%", 10);
        chatPlayerVarMatchPattern = Pattern.compile("%playervar:([a-zA-Z0-9_]{3,16}):(\\w+)(?::(\\d+))?%", 10);
        chatTargetedVarMatchPattern = Pattern.compile("%(castervar|targetvar):(\\w+)(?::(\\d+))?%", 10);
        argumentSubstitutionPattern = Pattern.compile("%arg:(\\d+):(\\w+)%", 10);
    }
}
