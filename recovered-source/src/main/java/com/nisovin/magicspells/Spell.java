/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.LinkedListMultimap
 *  com.google.common.collect.Multimap
 *  org.bukkit.Bukkit
 *  org.bukkit.GameMode
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.ArmorStand
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.EntityDamageEvent
 *  org.bukkit.event.entity.EntityDamageEvent$DamageCause
 *  org.bukkit.event.player.PlayerTeleportEvent
 *  org.bukkit.inventory.EntityEquipment
 *  org.bukkit.inventory.Inventory
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.inventory.PlayerInventory
 *  org.bukkit.inventory.meta.ItemMeta
 *  org.bukkit.permissions.Permissible
 *  org.bukkit.scoreboard.Scoreboard
 *  org.bukkit.util.BlockIterator
 *  org.bukkit.util.Vector
 */
package com.nisovin.magicspells;

import catt.snoop.magicspell112.SkillDamagesModifierType;
import catt.snoop.magicspell112.StrengthDamagesModifierType;
import catt.snoop.magicspell112.mana.ManaChangeReason;
import catt.snoop.magicspell112.mana.ManaHandler;
import com.google.common.collect.LinkedListMultimap;
import com.google.common.collect.Multimap;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.Perm;
import com.nisovin.magicspells.Subspell;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import com.nisovin.magicspells.events.IMagicSpellsCompatEvent;
import com.nisovin.magicspells.events.MagicSpellsEntityDamageByEntityEvent;
import com.nisovin.magicspells.events.SpellCastEvent;
import com.nisovin.magicspells.events.SpellCastedEvent;
import com.nisovin.magicspells.events.SpellTargetEvent;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.handlers.MoneyHandler;
import com.nisovin.magicspells.shaded.effectlib.Effect;
import com.nisovin.magicspells.spelleffects.EffectPosition;
import com.nisovin.magicspells.spelleffects.SpellEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.ArmorStandEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.EffectLibEffect;
import com.nisovin.magicspells.spelleffects.effecttypes.EntityEffect;
import com.nisovin.magicspells.spelleffects.trackers.EffectTracker;
import com.nisovin.magicspells.spells.BuffSpell;
import com.nisovin.magicspells.spells.PassiveSpell;
import com.nisovin.magicspells.util.BlockUtils;
import com.nisovin.magicspells.util.CastItem;
import com.nisovin.magicspells.util.ExperienceUtils;
import com.nisovin.magicspells.util.IntMap;
import com.nisovin.magicspells.util.InventoryUtil;
import com.nisovin.magicspells.util.LocationUtil;
import com.nisovin.magicspells.util.MagicConfig;
import com.nisovin.magicspells.util.SpellReagents;
import com.nisovin.magicspells.util.TargetInfo;
import com.nisovin.magicspells.util.TxtUtil;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.ValidTargetChecker;
import com.nisovin.magicspells.util.ValidTargetList;
import com.nisovin.magicspells.util.VariableMod;
import com.nisovin.magicspells.util.compat.EventUtil;
import com.nisovin.magicspells.util.magicitems.MagicItem;
import com.nisovin.magicspells.util.magicitems.MagicItems;
import com.nisovin.magicspells.util.managers.VariableManager;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerTeleportEvent;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.permissions.Permissible;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.util.BlockIterator;
import org.bukkit.util.Vector;
import party.folf.magicspells1_12.FDamageable;

public abstract class Spell
implements Comparable<Spell>,
Listener {
    protected Random random = new Random();
    protected MagicConfig config;
    protected Map<UUID, Long> nextCast;
    protected Map<String, Integer> xpGranted;
    protected Map<String, Integer> xpRequired;
    protected Map<Spell, Float> sharedCooldowns;
    protected Map<String, Map<EffectPosition, List<Runnable>>> callbacks;
    protected Multimap<String, VariableMod> variableModsCast;
    protected Multimap<String, VariableMod> variableModsCasted;
    protected Multimap<String, VariableMod> variableModsTarget;
    protected IntMap<UUID> chargesConsumed;
    protected EnumMap<EffectPosition, List<SpellEffect>> effects;
    protected Set<String> tags;
    protected Set<CastItem> bindableItems;
    protected Set<Material> losTransparentBlocks;
    protected Set<EffectTracker> effectTrackerSet;
    protected List<String> replaces;
    protected List<String> precludes;
    protected List<String> incantations;
    protected List<String> prerequisites;
    protected List<String> modifierStrings;
    protected List<String> worldRestrictions;
    protected List<String> rawSharedCooldowns;
    protected List<String> targetModifierStrings;
    protected List<String> locationModifierStrings;
    protected List<String> varModsCast;
    protected List<String> varModsCasted;
    protected List<String> varModsTarget;
    protected boolean debug;
    protected boolean obeyLos;
    protected boolean bindable;
    protected boolean beneficial;
    protected boolean helperSpell;
    protected boolean alwaysGranted;
    protected boolean interruptOnMove;
    protected boolean interruptOnCast;
    protected boolean interruptOnDamage;
    protected boolean castWithLeftClick;
    protected boolean castWithRightClick;
    protected boolean usePreciseCooldowns;
    protected boolean interruptOnTeleport;
    protected boolean ignoreGlobalCooldown;
    protected boolean spellPowerAffectsRange;
    protected boolean requireCastItemOnCommand;
    protected CastItem[] castItems;
    protected CastItem[] consumeCastItems;
    protected CastItem[] rightClickCastItems;
    protected String[] aliases;
    protected String name;
    protected String permName;
    protected String description;
    protected String internalName;
    protected String profilingKey;
    protected String rechargeSound;
    protected String soundOnCooldown;
    protected String danceCastSequence;
    protected String soundMissingReagents;
    protected String spellNameOnInterrupt;
    protected String strCost;
    protected String strCastSelf;
    protected String strCantCast;
    protected String strCantBind;
    protected String strCastStart;
    protected String strCastOthers;
    protected String strOnCooldown;
    protected String strWrongWorld;
    protected String strInterrupted;
    protected String strXpAutoLearned;
    protected String strWrongCastItem;
    protected String strModifierFailed;
    protected String strMissingReagents;
    protected ModifierSet modifiers;
    protected ModifierSet targetModifiers;
    protected ModifierSet locationModifiers;
    protected Spell spellOnInterrupt;
    protected SpellReagents reagents;
    protected ItemStack spellIcon;
    protected EntityDamageEvent.DamageCause targetDamageCause;
    protected ValidTargetList validTargetList;
    protected long nextCastServer;
    protected double targetDamageAmount;
    protected int range;
    protected int charges;
    protected int minRange;
    protected int castTime;
    protected int experience;
    protected int broadcastRange;
    protected float cooldown;
    protected float serverCooldown;
    public float StrengthDamagePercent;
    public float SkillDamagePercent;
    protected float minCooldown = -1.0f;
    protected float maxCooldown = -1.0f;
    public boolean SkillDamagesModifierType;
    public boolean StrengthDamagesModifierType;

    public Spell(MagicConfig config, String spellName) {
        this.config = config;
        this.internalName = spellName;
        this.callbacks = new HashMap<String, Map<EffectPosition, List<Runnable>>>();
        new StrengthDamagesModifierType();
        new SkillDamagesModifierType();
        this.loadConfigData(config, spellName);
    }

    private void loadConfigData(MagicConfig config, String spellName) {
        String[] split;
        String iconStr;
        Object sItems;
        String path = "spells." + spellName + '.';
        this.debug = config.getBoolean(path + "debug", false);
        this.name = config.getString(path + "name", spellName);
        this.profilingKey = "Spell:" + this.getClass().getName().replace("com.nisovin.magicspells.spells.", "") + '-' + spellName;
        List<String> temp = config.getStringList(path + "aliases", null);
        if (temp != null) {
            this.aliases = new String[temp.size()];
            this.aliases = temp.toArray(this.aliases);
        }
        this.helperSpell = config.getBoolean(path + "helper-spell", false);
        this.alwaysGranted = config.getBoolean(path + "always-granted", false);
        this.permName = config.getString(path + "permission-name", spellName);
        this.incantations = config.getStringList(path + "incantations", null);
        this.description = config.getString(path + "description", "");
        if (config.contains(path + "cast-item")) {
            sItems = config.getString(path + "cast-item", "-5").trim().replace(" ", "").split("(?=(?:(?:[^\"]*\"){2})*[^\"]*$)(?![^{]*})(?![^\\[]*\\])\\|+");
            this.castItems = this.setupCastItems((String[])sItems, "Spell '" + this.internalName + "' has an invalid cast item specified: %i");
        } else if (config.contains(path + "cast-items")) {
            sItems = config.getStringList(path + "cast-items", null);
            if (sItems == null) {
                sItems = new ArrayList();
            }
            this.castItems = this.setupCastItems(sItems.toArray(new String[0]), "Spell '" + this.internalName + "' has an invalid cast item specified: %i");
        } else {
            this.castItems = new CastItem[0];
        }
        if (config.contains(path + "right-click-cast-item")) {
            sItems = config.getString(path + "right-click-cast-item", "-5").trim().replace(" ", "").split("(?=(?:(?:[^\"]*\"){2})*[^\"]*$)(?![^{]*})(?![^\\[]*\\])\\|+");
            this.rightClickCastItems = this.setupCastItems((String[])sItems, "Spell '" + this.internalName + "' has an invalid right click cast item specified: %i");
        } else if (config.contains(path + "right-click-cast-items")) {
            sItems = config.getStringList(path + "right-click-cast-items", null);
            if (sItems == null) {
                sItems = new ArrayList();
            }
            this.rightClickCastItems = this.setupCastItems(sItems.toArray(new String[0]), "Spell '" + this.internalName + "' has an invalid right click cast item listed: %i");
        } else {
            this.rightClickCastItems = new CastItem[0];
        }
        if (config.contains(path + "consume-cast-item")) {
            sItems = config.getString(path + "consume-cast-item", "-5").trim().replace(" ", "").split("(?=(?:(?:[^\"]*\"){2})*[^\"]*$)(?![^{]*})(?![^\\[]*\\])\\|+");
            this.consumeCastItems = this.setupCastItems((String[])sItems, "Spell '" + this.internalName + "' has an invalid consume cast item specified: %i");
        } else if (config.contains(path + "consume-cast-items")) {
            sItems = config.getStringList(path + "consume-cast-items", null);
            if (sItems == null) {
                sItems = new ArrayList();
            }
            this.consumeCastItems = this.setupCastItems(sItems.toArray(new String[0]), "Spell '" + this.internalName + "' has an invalid consume cast item listed: %i");
        } else {
            this.consumeCastItems = new CastItem[0];
        }
        this.castWithLeftClick = config.getBoolean(path + "cast-with-left-click", MagicSpells.plugin.castWithLeftClick);
        this.castWithRightClick = config.getBoolean(path + "cast-with-right-click", MagicSpells.plugin.castWithRightClick);
        this.SkillDamagesModifierType = config.getBoolean(path + "skill-damages", false);
        this.StrengthDamagesModifierType = config.getBoolean(path + "strength-damages", false);
        this.usePreciseCooldowns = config.getBoolean(path + "use-precise-cooldowns", false);
        this.SkillDamagePercent = (float)config.getDouble(path + "skilldamage-percent", 0.0);
        this.StrengthDamagePercent = (float)config.getDouble(path + "strengthdamage-percent", 0.0);
        this.danceCastSequence = config.getString(path + "dance-cast-sequence", null);
        this.requireCastItemOnCommand = config.getBoolean(path + "require-cast-item-on-command", false);
        this.bindable = config.getBoolean(path + "bindable", true);
        List<String> bindables = config.getStringList(path + "bindable-items", null);
        if (bindables != null) {
            this.bindableItems = new HashSet<CastItem>();
            for (String str : bindables) {
                MagicItem magicItem = MagicItems.getMagicItemFromString(str);
                if (magicItem == null) {
                    MagicSpells.error("Spell '" + this.internalName + "' has an invalid bindable cast item specified: " + str);
                    continue;
                }
                ItemStack item = magicItem.getItemStack();
                if (item == null) {
                    MagicSpells.error("Spell '" + this.internalName + "' has an invalid bindable cast item specified: " + str);
                    continue;
                }
                this.bindableItems.add(new CastItem(item));
            }
        }
        if ((iconStr = config.getString(path + "spell-icon", null)) == null) {
            this.spellIcon = null;
        } else {
            MagicItem magicItem = MagicItems.getMagicItemFromString(iconStr);
            if (magicItem != null) {
                this.spellIcon = magicItem.getItemStack();
                if (this.spellIcon != null && !BlockUtils.isAir(this.spellIcon.getType())) {
                    this.spellIcon.setAmount(0);
                    if (!iconStr.contains("|")) {
                        ItemMeta iconMeta = this.spellIcon.getItemMeta();
                        iconMeta.setDisplayName(MagicSpells.getTextColor() + this.name);
                        this.spellIcon.setItemMeta(iconMeta);
                    }
                }
            }
        }
        this.experience = config.getInt(path + "experience", 0);
        this.broadcastRange = config.getInt(path + "broadcast-range", MagicSpells.plugin.broadcastRange);
        this.castTime = config.getInt(path + "cast-time", 0);
        this.interruptOnMove = config.getBoolean(path + "interrupt-on-move", true);
        this.interruptOnCast = config.getBoolean(path + "interrupt-on-cast", true);
        this.interruptOnDamage = config.getBoolean(path + "interrupt-on-damage", false);
        this.interruptOnTeleport = config.getBoolean(path + "interrupt-on-teleport", true);
        this.spellNameOnInterrupt = config.getString(path + "spell-on-interrupt", null);
        this.minRange = config.getInt(path + "min-range", 0);
        this.range = config.getInt(path + "range", 20);
        this.spellPowerAffectsRange = config.getBoolean(path + "spell-power-affects-range", false);
        this.obeyLos = config.getBoolean(path + "obey-los", true);
        if (config.contains(path + "can-target") || config.contains(path + "cant-target")) {
            List<String> canTarget = config.getStringList(path + "can-target", null);
            if (config.contains(path + "can-target") && !config.isList(path + "can-target")) {
                canTarget = Arrays.asList(config.getString(path + "can-target", "").split(","));
            }
            List<String> cantTarget = config.getStringList(path + "cant-target", null);
            if (config.contains(path + "cant-target") && !config.isList(path + "cant-target")) {
                cantTarget = Arrays.asList(config.getString(path + "cant-target", "").split(","));
            }
            this.validTargetList = new ValidTargetList(this, canTarget, cantTarget);
        } else {
            boolean targetPlayers = config.getBoolean(path + "target-players", true);
            boolean targetNonPlayers = config.getBoolean(path + "target-non-players", true);
            this.validTargetList = new ValidTargetList(targetPlayers, targetNonPlayers);
        }
        this.beneficial = config.getBoolean(path + "beneficial", this.isBeneficialDefault());
        this.targetDamageCause = null;
        String causeStr = config.getString(path + "target-damage-cause", null);
        if (causeStr != null) {
            for (EntityDamageEvent.DamageCause cause : EntityDamageEvent.DamageCause.values()) {
                if (!cause.name().equalsIgnoreCase(causeStr)) continue;
                this.targetDamageCause = cause;
                break;
            }
        }
        this.targetDamageAmount = config.getDouble(path + "target-damage-amount", 0.0);
        this.losTransparentBlocks = MagicSpells.getTransparentBlocks();
        if (config.contains(path + "los-transparent-blocks")) {
            this.losTransparentBlocks = Util.getMaterialList(config.getStringList(path + "los-transparent-blocks", Collections.emptyList()), HashSet::new);
            this.losTransparentBlocks.add(Material.AIR);
        }
        String cooldownRange = config.getString(path + "cooldown", "0");
        try {
            this.cooldown = Float.parseFloat(cooldownRange);
        }
        catch (NumberFormatException e) {
            String[] cdRange = cooldownRange.split("-");
            try {
                float min = Float.parseFloat(cdRange[0]);
                float max = Float.parseFloat(cdRange[1]);
                if (min > max) {
                    this.minCooldown = max;
                    this.maxCooldown = min;
                } else {
                    this.minCooldown = min;
                    this.maxCooldown = max;
                }
            }
            catch (NumberFormatException numberFormatException) {
                // empty catch block
            }
        }
        this.serverCooldown = (float)config.getDouble(path + "server-cooldown", 0.0);
        this.rawSharedCooldowns = config.getStringList(path + "shared-cooldowns", null);
        this.ignoreGlobalCooldown = config.getBoolean(path + "ignore-global-cooldown", false);
        this.charges = config.getInt(path + "charges", 0);
        this.rechargeSound = config.getString(path + "recharge-sound", "");
        this.nextCast = new WeakHashMap<UUID, Long>();
        this.chargesConsumed = new IntMap();
        this.nextCastServer = 0L;
        this.modifierStrings = config.getStringList(path + "modifiers", null);
        this.targetModifierStrings = config.getStringList(path + "target-modifiers", null);
        this.locationModifierStrings = config.getStringList(path + "location-modifiers", null);
        this.varModsCast = config.getStringList(path + "variable-mods-cast", null);
        this.varModsCasted = config.getStringList(path + "variable-mods-casted", null);
        this.varModsTarget = config.getStringList(path + "variable-mods-target", null);
        this.prerequisites = config.getStringList(path + "prerequisites", null);
        this.replaces = config.getStringList(path + "replaces", null);
        this.precludes = config.getStringList(path + "precludes", null);
        this.worldRestrictions = config.getStringList(path + "restrict-to-worlds", null);
        List<String> sXpGranted = config.getStringList(path + "xp-granted", null);
        List<String> sXpRequired = config.getStringList(path + "xp-required", null);
        if (sXpGranted != null) {
            this.xpGranted = new LinkedHashMap<String, Integer>();
            for (String s : sXpGranted) {
                split = s.split(" ");
                try {
                    int amt = Integer.parseInt(split[1]);
                    this.xpGranted.put(split[0], amt);
                }
                catch (NumberFormatException e) {
                    MagicSpells.error("Error in xp-granted entry for spell '" + this.internalName + "': " + s);
                }
            }
        }
        if (sXpRequired != null) {
            this.xpRequired = new LinkedHashMap<String, Integer>();
            for (String s : sXpRequired) {
                split = s.split(" ");
                try {
                    int amt = Integer.parseInt(split[1]);
                    this.xpRequired.put(split[0], amt);
                }
                catch (NumberFormatException e) {
                    MagicSpells.error("Error in xp-required entry for spell '" + this.internalName + "': " + s);
                }
            }
        }
        this.soundOnCooldown = config.getString(path + "sound-on-cooldown", MagicSpells.plugin.soundFailOnCooldown);
        this.soundMissingReagents = config.getString(path + "sound-missing-reagents", MagicSpells.plugin.soundFailMissingReagents);
        if (this.soundOnCooldown != null && this.soundOnCooldown.isEmpty()) {
            this.soundOnCooldown = null;
        }
        if (this.soundMissingReagents != null && this.soundMissingReagents.isEmpty()) {
            this.soundMissingReagents = null;
        }
        this.strCost = config.getString(path + "str-cost", null);
        this.strCantCast = config.getString(path + "str-cant-cast", MagicSpells.plugin.strCantCast);
        this.strCantBind = config.getString(path + "str-cant-bind", null);
        this.strCastSelf = config.getString(path + "str-cast-self", null);
        this.strCastStart = config.getString(path + "str-cast-start", null);
        this.strCastOthers = config.getString(path + "str-cast-others", null);
        this.strOnCooldown = config.getString(path + "str-on-cooldown", MagicSpells.plugin.strOnCooldown);
        this.strWrongWorld = config.getString(path + "str-wrong-world", MagicSpells.plugin.strWrongWorld);
        this.strInterrupted = config.getString(path + "str-interrupted", null);
        this.strXpAutoLearned = config.getString(path + "str-xp-auto-learned", MagicSpells.plugin.strXpAutoLearned);
        this.strWrongCastItem = config.getString(path + "str-wrong-cast-item", this.strCantCast);
        this.strModifierFailed = config.getString(path + "str-modifier-failed", null);
        this.strMissingReagents = config.getString(path + "str-missing-reagents", MagicSpells.plugin.strMissingReagents);
        if (this.strXpAutoLearned != null) {
            this.strXpAutoLearned = this.strXpAutoLearned.replace("%s", this.name);
        }
        this.tags = new HashSet<String>(config.getStringList(path + "tags", new ArrayList<String>()));
        this.tags.add("spell-class:" + this.getClass().getCanonicalName());
        this.tags.add("spell-package:" + this.getClass().getPackage().getName());
    }

    public Set<String> getTags() {
        return Collections.unmodifiableSet(this.tags);
    }

    public boolean hasTag(String tag) {
        return this.tags.contains(tag);
    }

    protected SpellReagents getConfigReagents(String option) {
        SpellReagents reagents = null;
        List<String> costList = this.config.getStringList("spells." + this.internalName + '.' + option, null);
        if (costList != null && !costList.isEmpty()) {
            reagents = new SpellReagents();
            block22: for (String costVal : costList) {
                try {
                    String[] data = costVal.split(" ");
                    int amt = 1;
                    float money = 1.0f;
                    switch (data[0].toLowerCase()) {
                        case "health": {
                            if (data.length > 1) {
                                amt = Integer.parseInt(data[1]);
                            }
                            reagents.setHealth(amt);
                            break;
                        }
                        case "mana": {
                            if (data.length > 1) {
                                amt = Integer.parseInt(data[1]);
                            }
                            reagents.setMana(amt);
                            break;
                        }
                        case "hunger": {
                            if (data.length > 1) {
                                amt = Integer.parseInt(data[1]);
                            }
                            reagents.setHunger(amt);
                            break;
                        }
                        case "experience": {
                            if (data.length > 1) {
                                amt = Integer.parseInt(data[1]);
                            }
                            reagents.setExperience(amt);
                            break;
                        }
                        case "levels": {
                            if (data.length > 1) {
                                amt = Integer.parseInt(data[1]);
                            }
                            reagents.setLevels(amt);
                            break;
                        }
                        case "durability": {
                            if (data.length > 1) {
                                amt = Integer.parseInt(data[1]);
                            }
                            reagents.setDurability(amt);
                            break;
                        }
                        case "money": {
                            if (data.length > 1) {
                                money = Float.parseFloat(data[1]);
                            }
                            reagents.setMoney(money);
                            break;
                        }
                        case "variable": {
                            reagents.addVariable(data[1], Double.parseDouble(data[2]));
                            break;
                        }
                        default: {
                            MagicItem magicItem;
                            if (data.length > 1) {
                                amt = Integer.parseInt(data[1]);
                            }
                            if ((magicItem = MagicItems.getMagicItemFromString(data[0])) == null) {
                                MagicSpells.error("Failed to process cost value for " + this.internalName + " spell: " + costVal);
                                continue block22;
                            }
                            ItemStack item = magicItem.getItemStack();
                            if (item == null) {
                                MagicSpells.error("Failed to process cost value for " + this.internalName + " spell: " + costVal);
                                continue block22;
                            }
                            item.setAmount(amt);
                            reagents.addItem(new SpellReagents.ReagentItem(item, amt));
                            break;
                        }
                    }
                }
                catch (Exception e) {
                    MagicSpells.error("Failed to process cost value for " + this.internalName + " spell: " + costVal);
                }
            }
        }
        return reagents;
    }

    protected void initializeVariables() {
        VariableMod varMod;
        String var;
        String[] data;
        if (this.varModsCast != null && !this.varModsCast.isEmpty()) {
            this.variableModsCast = LinkedListMultimap.create();
            for (String s : this.varModsCast) {
                try {
                    data = s.split(" ", 2);
                    var = data[0];
                    varMod = new VariableMod(data[1]);
                    this.variableModsCast.put((Object)var, (Object)varMod);
                }
                catch (Exception e) {
                    MagicSpells.error("Invalid variable-mods-cast option for spell '" + this.internalName + "': " + s);
                }
            }
        }
        if (this.varModsCasted != null && !this.varModsCasted.isEmpty()) {
            this.variableModsCasted = LinkedListMultimap.create();
            for (String s : this.varModsCasted) {
                try {
                    data = s.split(" ", 2);
                    var = data[0];
                    varMod = new VariableMod(data[1]);
                    this.variableModsCasted.put((Object)var, (Object)varMod);
                }
                catch (Exception e) {
                    MagicSpells.error("Invalid variable-mods-casted option for spell '" + this.internalName + "': " + s);
                }
            }
        }
        if (this.varModsTarget != null && !this.varModsTarget.isEmpty()) {
            this.variableModsTarget = LinkedListMultimap.create();
            for (String s : this.varModsTarget) {
                try {
                    data = s.split(" ", 2);
                    var = data[0];
                    varMod = new VariableMod(data[1]);
                    this.variableModsTarget.put((Object)var, (Object)varMod);
                }
                catch (Exception e) {
                    MagicSpells.error("Invalid variable-mods-target option for spell '" + this.internalName + "': " + s);
                }
            }
        }
        this.reagents = this.getConfigReagents("cost");
        if (this.reagents == null) {
            this.reagents = new SpellReagents();
        }
    }

    protected void initializeSpellEffects() {
        String path = "spells." + this.internalName + '.';
        this.effectTrackerSet = new HashSet<EffectTracker>();
        if (!this.config.contains(path + "effects")) {
            return;
        }
        this.effects = new EnumMap(EffectPosition.class);
        if (this.config.isList(path + "effects")) {
            List<String> effectsList = this.config.getStringList(path + "effects", null);
            if (effectsList == null) {
                return;
            }
            for (String eff : effectsList) {
                SpellEffect effect;
                String[] data = eff.split(" ", 3);
                EffectPosition pos = EffectPosition.getPositionFromString(data[0]);
                if (pos == null || (effect = MagicSpells.getSpellEffectManager().getSpellEffectByName(data[1])) == null) continue;
                effect.loadFromString(data.length > 2 ? data[2] : null);
                List e = this.effects.computeIfAbsent(pos, p -> new ArrayList());
                e.add(effect);
            }
            return;
        }
        if (!this.config.isSection(path + "effects")) {
            return;
        }
        for (String key : this.config.getKeys(path + "effects")) {
            SpellEffect effect;
            ConfigurationSection effConf = this.config.getSection(path + "effects." + key);
            EffectPosition pos = EffectPosition.getPositionFromString(effConf.getString("position", ""));
            if (pos == null || (effect = MagicSpells.getSpellEffectManager().getSpellEffectByName(effConf.getString("effect", ""))) == null) continue;
            effect.loadFromConfiguration(effConf);
            List e = this.effects.computeIfAbsent(pos, p -> new ArrayList());
            e.add(effect);
        }
    }

    protected void initializeModifiers() {
        if (this.modifierStrings != null && !this.modifierStrings.isEmpty()) {
            this.debug(2, "Adding modifiers to " + this.internalName + " spell");
            this.modifiers = new ModifierSet(this.modifierStrings);
            this.modifierStrings = null;
        }
        if (this.targetModifierStrings != null && !this.targetModifierStrings.isEmpty()) {
            this.debug(2, "Adding target modifiers to " + this.internalName + " spell");
            this.targetModifiers = new ModifierSet(this.targetModifierStrings);
            this.targetModifierStrings = null;
        }
        if (this.locationModifierStrings != null && !this.locationModifierStrings.isEmpty()) {
            this.debug(2, "Adding location modifiers to " + this.internalName + " spell");
            this.locationModifiers = new ModifierSet(this.locationModifierStrings);
            this.locationModifierStrings = null;
        }
        if (this.effects != null && !this.effects.isEmpty()) {
            for (EffectPosition position : this.effects.keySet()) {
                List<SpellEffect> spellEffects;
                if (position == null || (spellEffects = this.effects.get((Object)position)) == null || spellEffects.isEmpty()) continue;
                spellEffects.forEach(SpellEffect::initializeModifiers);
            }
        }
    }

    protected void initialize() {
        if (this.rawSharedCooldowns != null) {
            this.sharedCooldowns = new HashMap<Spell, Float>();
            for (String s : this.rawSharedCooldowns) {
                String[] data = s.split(" ");
                Spell spell = MagicSpells.getSpellByInternalName(data[0]);
                float cd = Float.parseFloat(data[1]);
                if (spell == null) continue;
                this.sharedCooldowns.put(spell, Float.valueOf(cd));
            }
            this.rawSharedCooldowns.clear();
            this.rawSharedCooldowns = null;
        }
        this.registerEvents();
        if (this.spellNameOnInterrupt != null && !this.spellNameOnInterrupt.isEmpty()) {
            this.spellOnInterrupt = MagicSpells.getSpellByInternalName(this.spellNameOnInterrupt);
        }
    }

    protected int getConfigInt(String key, int defaultValue) {
        return this.config.getInt("spells." + this.internalName + '.' + key, defaultValue);
    }

    protected boolean getConfigBoolean(String key, boolean defaultValue) {
        return this.config.getBoolean("spells." + this.internalName + '.' + key, defaultValue);
    }

    protected String getConfigString(String key, String defaultValue) {
        return this.config.getString("spells." + this.internalName + '.' + key, defaultValue);
    }

    protected Vector getConfigVector(String key, String defaultValue) {
        String[] vecStrings = this.getConfigString(key, defaultValue).split(",");
        return new Vector(Double.parseDouble(vecStrings[0]), Double.parseDouble(vecStrings[1]), Double.parseDouble(vecStrings[2]));
    }

    protected float getConfigFloat(String key, float defaultValue) {
        return (float)this.config.getDouble("spells." + this.internalName + '.' + key, defaultValue);
    }

    protected double getConfigDouble(String key, double defaultValue) {
        return this.config.getDouble("spells." + this.internalName + '.' + key, defaultValue);
    }

    protected List<Integer> getConfigIntList(String key, List<Integer> defaultValue) {
        return this.config.getIntList("spells." + this.internalName + '.' + key, defaultValue);
    }

    protected List<String> getConfigStringList(String key, List<String> defaultValue) {
        return this.config.getStringList("spells." + this.internalName + '.' + key, defaultValue);
    }

    protected Set<String> getConfigKeys() {
        return this.config.getKeys("spells." + this.internalName + '.' + "options");
    }

    protected ConfigurationSection getConfigSection(String key) {
        return this.config.getSection("spells." + this.internalName + '.' + key);
    }

    protected boolean isConfigString(String key) {
        return this.config.isString("spells." + this.internalName + '.' + key);
    }

    protected boolean isConfigSection(String key) {
        return this.config.isSection("spells." + this.internalName + '.' + key);
    }

    public final SpellCastResult cast(LivingEntity livingEntity) {
        return this.cast(livingEntity, 1.0f, null);
    }

    public final SpellCastResult cast(LivingEntity livingEntity, String[] args2) {
        return this.cast(livingEntity, 1.0f, args2);
    }

    public final SpellCastResult cast(LivingEntity livingEntity, float power, String[] args2) {
        PostCastAction action;
        SpellCastEvent spellCast = this.preCast(livingEntity, power, args2);
        if (spellCast == null) {
            return new SpellCastResult(SpellCastState.CANT_CAST, PostCastAction.HANDLE_NORMALLY);
        }
        int castTime = spellCast.getCastTime();
        if (castTime <= 0 || spellCast.getSpellCastState() != SpellCastState.NORMAL) {
            action = this.handleCast(spellCast);
        } else if (!this.preCastTimeCheck(livingEntity, args2)) {
            action = PostCastAction.ALREADY_HANDLED;
        } else {
            action = PostCastAction.DELAYED;
            this.sendMessage(this.strCastStart, livingEntity, args2);
            this.playSpellEffects(EffectPosition.START_CAST, (Entity)livingEntity);
            if (MagicSpells.plugin.useExpBarAsCastTimeBar) {
                new DelayedSpellCastWithBar(spellCast);
            } else {
                new DelayedSpellCast(spellCast);
            }
        }
        return new SpellCastResult(spellCast.getSpellCastState(), action);
    }

    protected SpellCastState getCastState(LivingEntity livingEntity) {
        if (livingEntity instanceof Player && !MagicSpells.getSpellbook((Player)livingEntity).canCast(this)) {
            return SpellCastState.CANT_CAST;
        }
        if (this.worldRestrictions != null && !this.worldRestrictions.contains(livingEntity.getWorld().getName())) {
            return SpellCastState.WRONG_WORLD;
        }
        if (MagicSpells.getNoMagicZoneManager() != null && MagicSpells.getNoMagicZoneManager().willFizzle(livingEntity, this)) {
            return SpellCastState.NO_MAGIC_ZONE;
        }
        if (this.onCooldown(livingEntity)) {
            return SpellCastState.ON_COOLDOWN;
        }
        if (!this.hasReagents(livingEntity)) {
            return SpellCastState.MISSING_REAGENTS;
        }
        return SpellCastState.NORMAL;
    }

    protected SpellCastEvent preCast(LivingEntity livingEntity, float power, String[] args2) {
        SpellCastState state = this.getCastState(livingEntity);
        this.debug(2, "    Spell cast state: " + (Object)((Object)state));
        SpellCastEvent event = new SpellCastEvent(this, livingEntity, state, power, args2, this.cooldown, this.reagents.clone(), this.castTime);
        EventUtil.call(event);
        if (event.isCancelled()) {
            this.debug(2, "    Spell cancelled");
            return null;
        }
        if (event.haveReagentsChanged()) {
            boolean hasReagents = this.hasReagents(livingEntity, event.getReagents());
            if (!hasReagents && state != SpellCastState.MISSING_REAGENTS) {
                event.setSpellCastState(SpellCastState.MISSING_REAGENTS);
                this.debug(2, "    Spell cast state changed: " + (Object)((Object)state));
            } else if (hasReagents && state == SpellCastState.MISSING_REAGENTS) {
                state = SpellCastState.NORMAL;
                event.setSpellCastState(state);
                this.debug(2, "    Spell cast state changed: " + (Object)((Object)state));
            }
        }
        if (event.hasSpellCastStateChanged()) {
            this.debug(2, "    Spell cast state changed: " + (Object)((Object)state));
        }
        if (Perm.NOCASTTIME.has((Permissible)livingEntity)) {
            event.setCastTime(0);
        }
        return event;
    }

    PostCastAction handleCast(SpellCastEvent spellCast) {
        long start = System.nanoTime();
        LivingEntity livingEntity = spellCast.getCaster();
        SpellCastState state = spellCast.getSpellCastState();
        String[] args2 = spellCast.getSpellArgs();
        float power = spellCast.getPower();
        this.debug(3, "    Power: " + power);
        this.debug(3, "    Cooldown: " + this.cooldown);
        if (MagicSpells.plugin.debug && args2 != null && args2.length > 0) {
            this.debug(3, "    Args: {" + Util.arrayJoin(args2, ',') + '}');
        }
        PostCastAction action = this.castSpell(livingEntity, state, power, args2);
        if (MagicSpells.plugin.enableProfiling) {
            Long total = MagicSpells.getProfilingTotalTime().get(this.profilingKey);
            if (total == null) {
                total = 0L;
            }
            total = total + (System.nanoTime() - start);
            MagicSpells.getProfilingTotalTime().put(this.profilingKey, total);
            Integer runs = MagicSpells.getProfilingRuns().get(this.profilingKey);
            if (runs == null) {
                runs = 0;
            }
            runs = runs + 1;
            MagicSpells.getProfilingRuns().put(this.profilingKey, runs);
        }
        this.postCast(spellCast, action);
        return action;
    }

    protected void postCast(SpellCastEvent spellCast, PostCastAction action) {
        this.debug(3, "    Post-cast action: " + (Object)((Object)action));
        LivingEntity livingEntity = spellCast.getCaster();
        SpellCastState state = spellCast.getSpellCastState();
        if (action != null && action != PostCastAction.ALREADY_HANDLED) {
            if (state == SpellCastState.NORMAL) {
                if (action.setCooldown()) {
                    this.setCooldown(livingEntity, spellCast.getCooldown());
                }
                if (action.chargeReagents()) {
                    this.removeReagents(livingEntity, spellCast.getReagents());
                }
                if (action.sendMessages()) {
                    this.sendMessages(livingEntity, spellCast.getSpellArgs());
                }
                if (this.experience > 0 && livingEntity instanceof Player) {
                    ((Player)livingEntity).giveExp(this.experience);
                }
            } else if (state == SpellCastState.ON_COOLDOWN) {
                MagicSpells.sendMessageAndFormat(this.strOnCooldown, livingEntity, spellCast.getSpellArgs(), "%c", Math.round(this.getCooldown(livingEntity)) + "", "%s", spellCast.getSpell().getName());
                this.playSpellEffects(EffectPosition.COOLDOWN, (Entity)livingEntity);
                if (this.soundOnCooldown != null && livingEntity instanceof Player) {
                    ((Player)livingEntity).playSound(livingEntity.getLocation(), this.soundOnCooldown, 1.0f, 1.0f);
                }
            } else if (state == SpellCastState.MISSING_REAGENTS) {
                MagicSpells.sendMessage(this.strMissingReagents, livingEntity, spellCast.getSpellArgs());
                this.playSpellEffects(EffectPosition.MISSING_REAGENTS, (Entity)livingEntity);
                if (MagicSpells.plugin.showStrCostOnMissingReagents && this.strCost != null && !this.strCost.isEmpty()) {
                    MagicSpells.sendMessage("    (" + this.strCost + ')', livingEntity, spellCast.getSpellArgs());
                }
                if (this.soundMissingReagents != null && livingEntity instanceof Player) {
                    ((Player)livingEntity).playSound(livingEntity.getLocation(), this.soundMissingReagents, 1.0f, 1.0f);
                }
            } else if (state == SpellCastState.CANT_CAST) {
                MagicSpells.sendMessage(this.strCantCast, livingEntity, spellCast.getSpellArgs());
            } else if (state == SpellCastState.NO_MAGIC_ZONE) {
                MagicSpells.getNoMagicZoneManager().sendNoMagicMessage(livingEntity, this);
            } else if (state == SpellCastState.WRONG_WORLD) {
                MagicSpells.sendMessage(this.strWrongWorld, livingEntity, spellCast.getSpellArgs());
            }
        }
        SpellCastedEvent event = new SpellCastedEvent(this, livingEntity, state, spellCast.getPower(), spellCast.getSpellArgs(), this.cooldown, this.reagents, action);
        EventUtil.call(event);
    }

    public void sendMessages(LivingEntity livingEntity, String[] args2) {
        this.sendMessage(this.strCastSelf, livingEntity, args2, "%a", livingEntity.getName());
        this.sendMessageNear(livingEntity, this.formatMessage(this.strCastOthers, "%a", livingEntity.getName()));
    }

    protected boolean preCastTimeCheck(LivingEntity livingEntity, String[] args2) {
        return true;
    }

    public abstract PostCastAction castSpell(LivingEntity var1, SpellCastState var2, float var3, String[] var4);

    public List<String> tabComplete(CommandSender sender, String partial) {
        return null;
    }

    protected List<String> tabCompletePlayerName(CommandSender sender, String partial) {
        ArrayList<String> matches = new ArrayList<String>();
        partial = partial.toLowerCase();
        for (Player p : Bukkit.getOnlinePlayers()) {
            String name = p.getName();
            if (!name.toLowerCase().startsWith(partial) || !sender.isOp() && sender instanceof Player && !((Player)sender).canSee(p)) continue;
            matches.add(name);
        }
        if (!matches.isEmpty()) {
            return matches;
        }
        return null;
    }

    protected List<String> tabCompleteSpellName(CommandSender sender, String partial) {
        return TxtUtil.tabCompleteSpellName(sender, partial);
    }

    public boolean castFromConsole(CommandSender sender, String[] args2) {
        return false;
    }

    public abstract boolean canCastWithItem();

    public abstract boolean canCastByCommand();

    public boolean isAlwaysGranted() {
        return this.alwaysGranted;
    }

    public boolean isIgnoringGlobalCooldown() {
        return !this.ignoreGlobalCooldown;
    }

    public boolean isValidItemForCastCommand(ItemStack item) {
        if (!this.requireCastItemOnCommand || this.castItems == null) {
            return false;
        }
        if (item == null && this.castItems.length == 1 && BlockUtils.isAir(this.castItems[0].getType())) {
            return false;
        }
        for (CastItem castItem : this.castItems) {
            if (!castItem.equals(item)) continue;
            return false;
        }
        return true;
    }

    public boolean canBind(CastItem item) {
        if (!this.bindable) {
            return false;
        }
        if (this.bindableItems == null) {
            return true;
        }
        return this.bindableItems.contains(item);
    }

    public ItemStack getSpellIcon() {
        return this.spellIcon;
    }

    public String getCostStr() {
        if (this.strCost == null || this.strCost.isEmpty()) {
            return null;
        }
        return this.strCost;
    }

    public boolean onCooldown(LivingEntity livingEntity) {
        if (Perm.NOCOOLDOWN.has((Permissible)livingEntity)) {
            return false;
        }
        if (this.charges > 0) {
            return this.chargesConsumed.get(livingEntity.getUniqueId()) >= this.charges;
        }
        if (this.serverCooldown > 0.0f && this.nextCastServer > System.currentTimeMillis()) {
            return true;
        }
        Long next = this.nextCast.get(livingEntity.getUniqueId());
        return next != null && next > System.currentTimeMillis();
    }

    public float getCooldown() {
        return this.cooldown;
    }

    public float getCooldown(LivingEntity livingEntity) {
        float c;
        if (this.charges > 0) {
            return -1.0f;
        }
        float cd = 0.0f;
        Long next = this.nextCast.get(livingEntity.getUniqueId());
        if (next != null) {
            c = (float)(next - System.currentTimeMillis()) / 1000.0f;
            float f = cd = c > 0.0f ? c : 0.0f;
        }
        if (this.serverCooldown > 0.0f && this.nextCastServer > System.currentTimeMillis() && (c = (float)(this.nextCastServer - System.currentTimeMillis()) / 1000.0f) > cd) {
            cd = c;
        }
        return cd;
    }

    public void setCooldown(LivingEntity livingEntity, float cooldown) {
        this.setCooldown(livingEntity, cooldown, true);
    }

    public void setCooldown(LivingEntity livingEntity, float cooldown, boolean activateSharedCooldowns) {
        if (cooldown > 0.0f || this.minCooldown > 0.0f) {
            float cd = cooldown;
            if (this.minCooldown != -1.0f) {
                cd = this.usePreciseCooldowns ? this.minCooldown + (this.maxCooldown - this.minCooldown) * this.random.nextFloat() : this.minCooldown + (float)this.random.nextInt((int)this.maxCooldown - (int)this.minCooldown + 1);
            }
            if (this.charges <= 0) {
                this.nextCast.put(livingEntity.getUniqueId(), System.currentTimeMillis() + (long)(cd * 1000.0f));
            } else {
                UUID uuid = livingEntity.getUniqueId();
                this.chargesConsumed.increment(uuid);
                MagicSpells.scheduleDelayedTask(() -> {
                    this.chargesConsumed.decrement(uuid);
                    this.playSpellEffects(EffectPosition.CHARGE_USE, (Entity)livingEntity);
                    if (this.rechargeSound == null) {
                        return;
                    }
                    if (this.rechargeSound.isEmpty()) {
                        return;
                    }
                    if (livingEntity instanceof Player) {
                        ((Player)livingEntity).playSound(livingEntity.getLocation(), this.rechargeSound, 1.0f, 1.0f);
                    }
                }, Math.round(20.0f * cd));
            }
        } else if (this.charges <= 0) {
            this.nextCast.remove(livingEntity.getUniqueId());
        } else {
            this.chargesConsumed.remove(livingEntity.getUniqueId());
        }
        if (this.serverCooldown > 0.0f) {
            this.nextCastServer = System.currentTimeMillis() + (long)(this.serverCooldown * 1000.0f);
        }
        if (activateSharedCooldowns && this.sharedCooldowns != null) {
            for (Map.Entry<Spell, Float> scd : this.sharedCooldowns.entrySet()) {
                scd.getKey().setCooldown(livingEntity, scd.getValue().floatValue(), false);
            }
        }
    }

    protected boolean hasReagents(LivingEntity livingEntity) {
        return this.hasReagents(livingEntity, this.reagents);
    }

    protected boolean hasReagents(LivingEntity livingEntity, SpellReagents reagents) {
        if (reagents == null) {
            return true;
        }
        return this.hasReagents(livingEntity, reagents.getItemsAsArray(), reagents.getHealth(), reagents.getMana(), reagents.getHunger(), reagents.getExperience(), reagents.getLevels(), reagents.getDurability(), reagents.getMoney(), reagents.getVariables());
    }

    private boolean hasReagents(LivingEntity livingEntity, SpellReagents.ReagentItem[] reagents, int healthCost, int manaCost, int hungerCost, int experienceCost, int levelsCost, int durabilityCost, float moneyCost, Map<String, Double> variables) {
        block19: {
            if (Perm.NOREAGENTS.has((Permissible)livingEntity)) {
                return true;
            }
            if (livingEntity instanceof Player) {
                MoneyHandler moneyHandler;
                if (!(manaCost <= 0 || MagicSpells.getManaHandler() != null && MagicSpells.getManaHandler().hasMana((Player)livingEntity, manaCost))) {
                    return false;
                }
                if (hungerCost > 0 && ((Player)livingEntity).getFoodLevel() < hungerCost) {
                    return false;
                }
                if (experienceCost > 0 && !ExperienceUtils.hasExp((Player)livingEntity, experienceCost)) {
                    return false;
                }
                if (levelsCost > 0 && ((Player)livingEntity).getLevel() < levelsCost) {
                    return false;
                }
                if (moneyCost > 0.0f && ((moneyHandler = MagicSpells.getMoneyHandler()) == null || !moneyHandler.hasMoney((Player)livingEntity, moneyCost))) {
                    return false;
                }
                if (variables != null) {
                    VariableManager varMan = MagicSpells.getVariableManager();
                    if (varMan == null) {
                        return false;
                    }
                    for (Map.Entry entry : variables.entrySet()) {
                        double val = (Double)entry.getValue();
                        if (!(val > 0.0) || !(varMan.getValue((String)entry.getKey(), (Player)livingEntity) < val)) continue;
                        return false;
                    }
                }
            }
            if (healthCost > 0 && livingEntity.getHealth() <= (double)healthCost) {
                return false;
            }
            if (durabilityCost > 0) {
                ItemStack inHand = livingEntity.getEquipment().getItemInMainHand();
                if (inHand == null) {
                    return false;
                }
                if (!FDamageable.isDamageable(inHand)) {
                    return false;
                }
                if (FDamageable.of(inHand).getDamage() >= inHand.getType().getMaxDurability()) {
                    return false;
                }
            }
            if (reagents == null) break block19;
            if (livingEntity instanceof Player) {
                PlayerInventory playerInventory = ((Player)livingEntity).getInventory();
                for (SpellReagents.ReagentItem item : reagents) {
                    if (item == null || InventoryUtil.inventoryContains((Inventory)playerInventory, item)) continue;
                    return false;
                }
            } else {
                EntityEquipment entityEquipment = livingEntity.getEquipment();
                for (SpellReagents.ReagentItem item : reagents) {
                    if (item == null || InventoryUtil.inventoryContains(entityEquipment, item)) continue;
                    return false;
                }
            }
        }
        return true;
    }

    protected void removeReagents(LivingEntity livingEntity) {
        this.removeReagents(livingEntity, this.reagents);
    }

    protected void removeReagents(LivingEntity livingEntity, SpellReagents reagents) {
        this.removeReagents(livingEntity, reagents.getItemsAsArray(), reagents.getHealth(), reagents.getMana(), reagents.getHunger(), reagents.getExperience(), reagents.getLevels(), reagents.getDurability(), reagents.getMoney(), reagents.getVariables());
    }

    private void removeReagents(LivingEntity livingEntity, SpellReagents.ReagentItem[] reagents, int healthCost, int manaCost, int hungerCost, int experienceCost, int levelsCost, int durabilityCost, float moneyCost, Map<String, Double> variables) {
        ItemStack inHand;
        if (Perm.NOREAGENTS.has((Permissible)livingEntity)) {
            return;
        }
        if (reagents != null) {
            for (SpellReagents.ReagentItem item : reagents) {
                if (item == null) continue;
                if (livingEntity instanceof Player) {
                    Util.removeFromInventory((Inventory)((Player)livingEntity).getInventory(), item);
                    continue;
                }
                if (livingEntity.getEquipment() == null) continue;
                Util.removeFromInventory(livingEntity.getEquipment(), item);
            }
        }
        if (livingEntity instanceof Player) {
            VariableManager varMan;
            MoneyHandler moneyHandler;
            if (manaCost != 0) {
                MagicSpells.getManaHandler().addMana((Player)livingEntity, -manaCost, ManaChangeReason.SPELL_COST);
            }
            if (hungerCost != 0) {
                int f = ((Player)livingEntity).getFoodLevel() - hungerCost;
                if (f < 0) {
                    f = 0;
                }
                if (f > 20) {
                    f = 20;
                }
                ((Player)livingEntity).setFoodLevel(f);
            }
            if (experienceCost != 0) {
                ExperienceUtils.changeExp((Player)livingEntity, -experienceCost);
            }
            if (moneyCost != 0.0f && (moneyHandler = MagicSpells.getMoneyHandler()) != null) {
                if (moneyCost > 0.0f) {
                    moneyHandler.removeMoney((Player)livingEntity, moneyCost);
                } else {
                    moneyHandler.addMoney((Player)livingEntity, moneyCost);
                }
            }
            if (levelsCost != 0) {
                int lvl = ((Player)livingEntity).getLevel() - levelsCost;
                if (lvl < 0) {
                    lvl = 0;
                }
                ((Player)livingEntity).setLevel(lvl);
            }
            if (variables != null && (varMan = MagicSpells.getVariableManager()) != null) {
                for (Map.Entry<String, Double> var : variables.entrySet()) {
                    varMan.set(var.getKey(), (Player)livingEntity, varMan.getValue(var.getKey(), (Player)livingEntity) - var.getValue());
                }
            }
        }
        if (healthCost != 0) {
            double h = livingEntity.getHealth() - (double)healthCost;
            if (h < 0.0) {
                h = 0.0;
            }
            if (h > Util.getMaxHealth(livingEntity)) {
                h = Util.getMaxHealth(livingEntity);
            }
            livingEntity.setHealth(h);
        }
        if (durabilityCost != 0 && (inHand = livingEntity.getEquipment().getItemInMainHand()) != null && FDamageable.isDamageable(inHand) && inHand.getType().getMaxDurability() > 0) {
            short newDura = (short)(FDamageable.of(inHand).getDamage() + durabilityCost);
            if (newDura < 0) {
                newDura = 0;
            }
            if (newDura >= inHand.getType().getMaxDurability()) {
                livingEntity.getEquipment().setItemInMainHand(null);
            } else {
                FDamageable.of(inHand).setDamage(newDura);
            }
        }
    }

    protected int getRange(float power) {
        return this.spellPowerAffectsRange ? Math.round((float)this.range * power) : this.range;
    }

    protected TargetInfo<Player> getTargetedPlayer(LivingEntity livingEntity, float power) {
        TargetInfo<LivingEntity> target = this.getTargetedEntity(livingEntity, power, true, null);
        if (target == null) {
            return null;
        }
        if (!(target.getTarget() instanceof Player)) {
            return null;
        }
        return new TargetInfo<Player>((Player)target.getTarget(), target.getPower());
    }

    protected TargetInfo<LivingEntity> getTargetedEntity(LivingEntity livingEntity, float power) {
        return this.getTargetedEntity(livingEntity, power, false, null);
    }

    protected TargetInfo<LivingEntity> getTargetedEntity(LivingEntity livingEntity, float power, ValidTargetChecker checker) {
        return this.getTargetedEntity(livingEntity, power, false, checker);
    }

    protected TargetInfo<LivingEntity> getTargetedEntity(LivingEntity livingEntity, float power, boolean forceTargetPlayers, ValidTargetChecker checker) {
        BlockIterator bi;
        int range = this.getRange(power);
        List ne = livingEntity.getNearbyEntities((double)range, (double)range, (double)range);
        List<LivingEntity> entities = MagicSpells.plugin.checkWorldPvpFlag && this.validTargetList.canTargetPlayers() && !this.isBeneficial() && !livingEntity.getWorld().getPVP() ? this.validTargetList.filterTargetListCastingAsLivingEntities(livingEntity, ne, false) : (forceTargetPlayers ? this.validTargetList.filterTargetListCastingAsLivingEntities(livingEntity, ne, true) : this.validTargetList.filterTargetListCastingAsLivingEntities(livingEntity, ne));
        try {
            bi = new BlockIterator(livingEntity, range);
        }
        catch (IllegalStateException e) {
            DebugHandler.debugIllegalState(e);
            return null;
        }
        double xTolLower = 0.75;
        double xTolUpper = 1.75;
        double yTolLower = 1.0;
        double yTolUpper = 2.5;
        double zTolLower = 0.75;
        double zTolUpper = 1.75;
        for (int i = 0; i < this.minRange && bi.hasNext(); ++i) {
            bi.next();
        }
        while (bi.hasNext()) {
            Block b = bi.next();
            int bx = b.getX();
            int by = b.getY();
            int bz = b.getZ();
            if (this.obeyLos && !BlockUtils.isTransparent(this, b)) break;
            for (LivingEntity e : entities) {
                LivingEntity target;
                Location l = e.getLocation();
                double ex = l.getX();
                double ey = l.getY();
                double ez = l.getZ();
                if (!((double)bx - xTolLower <= ex) || !(ex <= (double)bx + xTolUpper) || !((double)bz - zTolLower <= ez) || !(ez <= (double)bz + zTolUpper) || !((double)by - yTolLower <= ey) || !(ey <= (double)by + yTolUpper) || (target = e) instanceof Player && (((Player)target).getGameMode() == GameMode.CREATIVE || ((Player)target).getGameMode() == GameMode.SPECTATOR) || MagicSpells.getNoMagicZoneManager() != null && MagicSpells.getNoMagicZoneManager().willFizzle(target.getLocation(), this)) continue;
                if (target instanceof Player && MagicSpells.plugin.checkScoreboardTeams) {
                    Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
                    if (livingEntity instanceof Player) {
                        scoreboard.getEntryTeam(livingEntity.getName());
                    }
                    scoreboard.getEntryTeam(target.getName());
                }
                IMagicSpellsCompatEvent event = new SpellTargetEvent(this, livingEntity, target, power);
                EventUtil.call(event);
                if (event.isCancelled()) continue;
                target = event.getTarget();
                power = event.getPower();
                if (this.targetDamageCause != null) {
                    event = new MagicSpellsEntityDamageByEntityEvent((Entity)livingEntity, (Entity)target, this.targetDamageCause, this.targetDamageAmount);
                    EventUtil.call(event);
                    if (event.isCancelled()) continue;
                }
                if (target != null && checker != null && !checker.isValidTarget(target)) continue;
                return new TargetInfo<LivingEntity>(target, power);
            }
        }
        return null;
    }

    protected Block getTargetedBlock(LivingEntity entity, float power) {
        return BlockUtils.getTargetBlock(this, entity, this.spellPowerAffectsRange ? Math.round((float)this.range * power) : this.range);
    }

    protected List<Block> getLastTwoTargetedBlocks(LivingEntity entity, float power) {
        return BlockUtils.getLastTwoTargetBlock(this, entity, this.spellPowerAffectsRange ? Math.round((float)this.range * power) : this.range);
    }

    public Set<Material> getLosTransparentBlocks() {
        return this.losTransparentBlocks;
    }

    public boolean isTransparent(Block block) {
        return !this.losTransparentBlocks.contains(block.getType());
    }

    protected void playSpellEffects(Entity pos1, Entity pos2) {
        this.playSpellEffects(EffectPosition.CASTER, pos1);
        this.playSpellEffects(EffectPosition.TARGET, pos2);
        this.playSpellEffectsTrail(pos1.getLocation(), pos2.getLocation());
    }

    protected void playSpellEffects(Entity pos1, Location pos2) {
        this.playSpellEffects(EffectPosition.CASTER, pos1);
        this.playSpellEffects(EffectPosition.TARGET, pos2);
        this.playSpellEffectsTrail(pos1.getLocation(), pos2);
    }

    protected void playSpellEffects(Location pos1, Entity pos2) {
        this.playSpellEffects(EffectPosition.CASTER, pos1);
        this.playSpellEffects(EffectPosition.TARGET, pos2);
        this.playSpellEffectsTrail(pos1, pos2.getLocation());
    }

    protected void playSpellEffects(Location pos1, Location pos2) {
        this.playSpellEffects(EffectPosition.CASTER, pos1);
        this.playSpellEffects(EffectPosition.TARGET, pos2);
        this.playSpellEffectsTrail(pos1, pos2);
    }

    protected void playSpellEffects(EffectPosition pos, Entity entity) {
        if (this.effects == null) {
            return;
        }
        List<SpellEffect> effectsList = this.effects.get((Object)pos);
        if (effectsList == null) {
            return;
        }
        for (SpellEffect effect : effectsList) {
            List<Runnable> runnables;
            Player p;
            Map<EffectPosition, List<Runnable>> runnablesMap;
            Runnable canceler = effect.playEffect(entity);
            if (canceler == null || !(entity instanceof Player) || (runnablesMap = this.callbacks.get((p = (Player)entity).getUniqueId().toString())) == null || (runnables = runnablesMap.get((Object)pos)) == null) continue;
            runnables.add(canceler);
        }
    }

    protected void playSpellEffects(EffectPosition pos, Location location) {
        if (this.effects == null) {
            return;
        }
        List<SpellEffect> effectsList = this.effects.get((Object)pos);
        if (effectsList == null) {
            return;
        }
        for (SpellEffect effect : effectsList) {
            effect.playEffect(location);
        }
    }

    protected Set<Effect> playSpellEffectLibEffects(EffectPosition pos, Location location) {
        if (this.effects == null) {
            return null;
        }
        List<SpellEffect> effectsList = this.effects.get((Object)pos);
        if (effectsList == null) {
            return null;
        }
        HashSet<Effect> spellEffects = new HashSet<Effect>();
        for (SpellEffect effect : effectsList) {
            if (!(effect instanceof EffectLibEffect)) continue;
            spellEffects.add(effect.playEffectLib(location));
        }
        return spellEffects;
    }

    protected Set<Entity> playSpellEntityEffects(EffectPosition pos, Location location) {
        if (this.effects == null) {
            return null;
        }
        List<SpellEffect> effectsList = this.effects.get((Object)pos);
        if (effectsList == null) {
            return null;
        }
        HashSet<Entity> entities = new HashSet<Entity>();
        for (SpellEffect effect : effectsList) {
            if (!(effect instanceof EntityEffect)) continue;
            entities.add(effect.playEntityEffect(location));
        }
        return entities;
    }

    protected Set<ArmorStand> playSpellArmorStandEffects(EffectPosition pos, Location location, Player caster) {
        if (this.effects == null) {
            return null;
        }
        List<SpellEffect> effectsList = this.effects.get((Object)pos);
        if (effectsList == null) {
            return null;
        }
        HashSet<ArmorStand> armorStands = new HashSet<ArmorStand>();
        for (SpellEffect effect : effectsList) {
            if (!(effect instanceof ArmorStandEffect)) continue;
            armorStands.add(effect.playArmorStandEffect(location, caster));
        }
        return armorStands;
    }

    protected void playSpellEffectsTrail(Location loc1, Location loc2) {
        List<SpellEffect> rTrailEffects;
        if (this.effects == null) {
            return;
        }
        if (!LocationUtil.isSameWorld(loc1, loc2)) {
            return;
        }
        List<SpellEffect> effectsList = this.effects.get((Object)EffectPosition.TRAIL);
        if (effectsList != null) {
            for (SpellEffect effect : effectsList) {
                effect.playEffect(loc1, loc2);
            }
        }
        if ((rTrailEffects = this.effects.get((Object)EffectPosition.REVERSE_LINE)) != null) {
            for (SpellEffect effect : rTrailEffects) {
                effect.playEffect(loc2, loc1);
            }
        }
    }

    public void playTrackingLinePatterns(EffectPosition pos, Location origin, Location target, Entity originEntity, Entity targetEntity) {
        if (this.effects == null) {
            return;
        }
        List<SpellEffect> spellEffects = this.effects.get((Object)pos);
        if (spellEffects == null) {
            return;
        }
        for (SpellEffect e : spellEffects) {
            e.playTrackingLinePatterns(origin, target, originEntity, targetEntity);
        }
    }

    public void initializePlayerEffectTracker(Player p) {
        if (this.callbacks == null) {
            return;
        }
        String key = p.getUniqueId().toString();
        EnumMap entry = new EnumMap(EffectPosition.class);
        for (EffectPosition pos : EffectPosition.values()) {
            ArrayList runnables = new ArrayList();
            entry.put(pos, runnables);
        }
        this.callbacks.put(key, entry);
    }

    public void unloadPlayerEffectTracker(Player p) {
        String uuid = p.getUniqueId().toString();
        for (EffectPosition pos : EffectPosition.values()) {
            this.cancelEffects(pos, uuid);
        }
        this.callbacks.remove(uuid);
    }

    public void cancelEffects(EffectPosition pos, String uuid) {
        if (this.callbacks == null) {
            return;
        }
        if (this.callbacks.get(uuid) == null) {
            return;
        }
        List<Runnable> cancelers = this.callbacks.get(uuid).get((Object)pos);
        while (!cancelers.isEmpty()) {
            Runnable c = cancelers.iterator().next();
            if (c instanceof Effect) {
                Effect eff = (Effect)c;
                eff.cancel();
            } else {
                c.run();
            }
            cancelers.remove(c);
        }
    }

    public void cancelEffectForAllPlayers(EffectPosition pos) {
        for (String key : this.callbacks.keySet()) {
            this.cancelEffects(pos, key);
        }
    }

    public Set<EffectTracker> getEffectTrackers() {
        return this.effectTrackerSet;
    }

    protected void playSpellEffectsBuff(Entity entity, SpellEffect.SpellEffectActiveChecker checker) {
        EffectTracker tracker;
        if (this.effects == null) {
            return;
        }
        List<SpellEffect> effectsList = this.effects.get((Object)EffectPosition.BUFF);
        if (effectsList != null) {
            for (SpellEffect effect : effectsList) {
                tracker = effect.playEffectWhileActiveOnEntity(entity, checker);
                if (this instanceof BuffSpell) {
                    tracker.setBuffSpell((BuffSpell)this);
                }
                this.effectTrackerSet.add(tracker);
            }
        }
        if ((effectsList = this.effects.get((Object)EffectPosition.ORBIT)) != null) {
            for (SpellEffect effect : effectsList) {
                tracker = effect.playEffectWhileActiveOrbit(entity, checker);
                if (this instanceof BuffSpell) {
                    tracker.setBuffSpell((BuffSpell)this);
                }
                this.effectTrackerSet.add(tracker);
            }
        }
    }

    protected void registerEvents() {
        this.registerEvents(this);
    }

    protected void registerEvents(Listener listener) {
        MagicSpells.registerEvents(listener);
    }

    protected void unregisterEvents(Listener listener) {
        HandlerList.unregisterAll((Listener)listener);
    }

    protected int scheduleDelayedTask(Runnable task, int delay) {
        return MagicSpells.scheduleDelayedTask(task, delay);
    }

    protected int scheduleRepeatingTask(Runnable task, int delay, int interval) {
        return MagicSpells.scheduleRepeatingTask(task, delay, interval);
    }

    protected CastItem[] setupCastItems(String[] items, String errorMessage) {
        CastItem[] castItems = new CastItem[items.length];
        for (int i = 0; i < items.length; ++i) {
            MagicItem magicItem = MagicItems.getMagicItemFromString(items[i]);
            if (magicItem == null) {
                MagicSpells.error(errorMessage.replace("%i", items[i]));
                continue;
            }
            ItemStack item = magicItem.getItemStack();
            if (item == null) {
                MagicSpells.error(errorMessage.replace("%i", items[i]));
                continue;
            }
            castItems[i] = new CastItem(item);
        }
        return castItems;
    }

    protected Subspell initSubspell(String subspellName, String errorMessage) {
        if (subspellName.isEmpty()) {
            return null;
        }
        Subspell subspell = new Subspell(subspellName);
        if (!subspell.process()) {
            MagicSpells.error(errorMessage);
            subspell = null;
        }
        return subspell;
    }

    protected String formatMessage(String message, String ... replacements) {
        return MagicSpells.formatMessage(message, replacements);
    }

    protected void sendMessage(LivingEntity livingEntity, String message, String ... replacements) {
        this.sendMessage(message, livingEntity, null, replacements);
    }

    protected void sendMessage(LivingEntity livingEntity, String message) {
        this.sendMessage(message, livingEntity, null);
    }

    protected void sendMessage(String message, LivingEntity livingEntity, String[] args2) {
        MagicSpells.sendMessage(message, livingEntity, args2);
    }

    protected void sendMessage(String message, LivingEntity livingEntity, String[] args2, String ... replacements) {
        MagicSpells.sendMessageAndFormat(message, livingEntity, args2, replacements);
    }

    protected void sendMessageNear(LivingEntity livingEntity, String message) {
        this.sendMessageNear(livingEntity, null, message, this.broadcastRange, MagicSpells.NULL_ARGS);
    }

    protected void sendMessageNear(LivingEntity livingEntity, Player ignore, String message, int range, String[] args2) {
        if (message == null) {
            return;
        }
        if (message.isEmpty()) {
            return;
        }
        if (Perm.SILENT.has((Permissible)livingEntity)) {
            return;
        }
        int rangeDoubled = range << 1;
        List entities = livingEntity.getNearbyEntities((double)rangeDoubled, (double)rangeDoubled, (double)rangeDoubled);
        for (Entity entity : entities) {
            if (!(entity instanceof Player) || entity == livingEntity || entity == ignore) continue;
            for (String msg : message.split("\n")) {
                if (msg.isEmpty()) continue;
                entity.sendMessage(Util.colorize(MagicSpells.getTextColor() + msg));
            }
        }
    }

    public String getInternalName() {
        return this.internalName;
    }

    public String getName() {
        if (this.name != null && !this.name.isEmpty()) {
            return this.name;
        }
        return this.internalName;
    }

    public String getPermissionName() {
        return this.permName;
    }

    public boolean isHelperSpell() {
        return this.helperSpell;
    }

    public String getCantBindError() {
        return this.strCantBind;
    }

    public String[] getAliases() {
        return this.aliases;
    }

    public List<String> getIncantations() {
        return this.incantations;
    }

    public CastItem[] getCastItems() {
        return this.castItems;
    }

    public CastItem[] getRightClickCastItems() {
        return this.rightClickCastItems;
    }

    public CastItem[] getConsumeCastItems() {
        return this.consumeCastItems;
    }

    public String getDanceCastSequence() {
        return this.danceCastSequence;
    }

    public String getDescription() {
        return this.description;
    }

    public SpellReagents getReagents() {
        return this.reagents;
    }

    public String getConsoleName() {
        return MagicSpells.plugin.strConsoleName;
    }

    public String getStrWrongCastItem() {
        return this.strWrongCastItem;
    }

    public final boolean isBeneficial() {
        return this.beneficial;
    }

    public boolean isBeneficialDefault() {
        return false;
    }

    public ModifierSet getModifiers() {
        return this.modifiers;
    }

    public ModifierSet getTargetModifiers() {
        return this.targetModifiers;
    }

    public ModifierSet getLocationModifiers() {
        return this.locationModifiers;
    }

    public String getStrModifierFailed() {
        return this.strModifierFailed;
    }

    public Map<String, Integer> getXpGranted() {
        return this.xpGranted;
    }

    public Map<String, Integer> getXpRequired() {
        return this.xpRequired;
    }

    public String getStrXpLearned() {
        return this.strXpAutoLearned;
    }

    public Map<UUID, Long> getCooldowns() {
        return this.nextCast;
    }

    public Multimap<String, VariableMod> getVariableModsCast() {
        return this.variableModsCast;
    }

    public Multimap<String, VariableMod> getVariableModsCasted() {
        return this.variableModsCasted;
    }

    public Multimap<String, VariableMod> getVariableModsTarget() {
        return this.variableModsTarget;
    }

    void setCooldownManually(UUID uuid, long nextCast) {
        this.nextCast.put(uuid, nextCast);
    }

    protected void debug(int level, String message) {
        if (this.debug) {
            MagicSpells.debug(level, message);
        }
    }

    protected void turnOff() {
    }

    @Override
    public int compareTo(Spell spell) {
        return this.name.compareTo(spell.name);
    }

    public boolean equals(Object o) {
        return o instanceof Spell && ((Spell)o).internalName.equals(this.internalName);
    }

    public int hashCode() {
        return this.internalName.hashCode();
    }

    public ValidTargetChecker getValidTargetChecker() {
        return null;
    }

    public class DelayedSpellCastWithBar
    implements Runnable,
    Listener {
        private final LivingEntity livingEntity;
        private final Location prevLoc;
        private final Spell spell;
        private final SpellCastEvent spellCast;
        private final int castTime;
        private final int taskId;
        private boolean cancelled = false;
        private final int interval = 5;
        private int elapsed = 0;

        public DelayedSpellCastWithBar(SpellCastEvent spellCast) {
            this.spellCast = spellCast;
            this.livingEntity = spellCast.getCaster();
            this.spell = spellCast.getSpell();
            this.prevLoc = this.livingEntity.getLocation().clone();
            this.castTime = spellCast.getCastTime();
            if (this.livingEntity instanceof Player) {
                MagicSpells.getExpBarManager().lock((Player)this.livingEntity, this);
            }
            this.taskId = Spell.this.scheduleRepeatingTask(this, 5, 5);
            Spell.this.registerEvents(this);
        }

        @Override
        public void run() {
            if (!this.cancelled && this.livingEntity.isValid() && !this.livingEntity.isDead()) {
                this.elapsed += 5;
                Location currLoc = this.livingEntity.getLocation();
                double motionToleranceX = 0.2;
                double motionToleranceY = 0.2;
                double motionToleranceZ = 0.2;
                if (!Spell.this.interruptOnMove || Math.abs(currLoc.getX() - this.prevLoc.getX()) < motionToleranceX && Math.abs(currLoc.getY() - this.prevLoc.getY()) < motionToleranceY && Math.abs(currLoc.getZ() - this.prevLoc.getZ()) < motionToleranceZ) {
                    if (this.elapsed >= this.castTime) {
                        if (!this.spell.hasReagents(this.livingEntity, Spell.this.reagents)) {
                            this.spellCast.setSpellCastState(SpellCastState.MISSING_REAGENTS);
                        }
                        this.spell.handleCast(this.spellCast);
                        this.cancelled = true;
                    }
                    if (this.livingEntity instanceof Player) {
                        MagicSpells.getExpBarManager().update((Player)this.livingEntity, 0, (float)this.elapsed / (float)this.castTime, this);
                    }
                } else {
                    this.interrupt();
                }
            } else {
                this.end();
            }
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onDamage(EntityDamageEvent event) {
            if (!Spell.this.interruptOnDamage) {
                return;
            }
            if (this.cancelled) {
                return;
            }
            if (!event.getEntity().equals(this.livingEntity)) {
                return;
            }
            this.cancelled = true;
            this.interrupt();
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onSpellCast(SpellCastEvent event) {
            LivingEntity caster = event.getCaster();
            if (!Spell.this.interruptOnCast) {
                return;
            }
            if (this.cancelled) {
                return;
            }
            if (event.getSpell() instanceof PassiveSpell) {
                return;
            }
            if (caster == null) {
                return;
            }
            if (!caster.equals(this.livingEntity)) {
                return;
            }
            this.cancelled = true;
            this.interrupt();
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onTeleport(PlayerTeleportEvent event) {
            if (Spell.this.interruptOnTeleport && !this.cancelled && event.getPlayer().equals(this.livingEntity)) {
                this.cancelled = true;
                this.interrupt();
            }
        }

        private void interrupt() {
            Spell.this.sendMessage(Spell.this.strInterrupted, this.livingEntity, null);
            this.end();
            if (Spell.this.spellOnInterrupt != null) {
                Spell.this.spellOnInterrupt.castSpell(this.livingEntity, SpellCastState.NORMAL, this.spellCast.getPower(), null);
            }
        }

        private void end() {
            this.cancelled = true;
            MagicSpells.cancelTask(this.taskId);
            Spell.this.unregisterEvents(this);
            if (this.livingEntity instanceof Player) {
                MagicSpells.getExpBarManager().unlock((Player)this.livingEntity, this);
                MagicSpells.getExpBarManager().update((Player)this.livingEntity, ((Player)this.livingEntity).getLevel(), ((Player)this.livingEntity).getExp());
                ManaHandler mana = MagicSpells.getManaHandler();
                if (mana != null) {
                    mana.showMana((Player)this.livingEntity);
                }
            }
        }
    }

    public class DelayedSpellCast
    implements Runnable,
    Listener {
        private final LivingEntity livingEntity;
        private final Location prevLoc;
        private final Spell spell;
        private final SpellCastEvent spellCast;
        private final int taskId;
        private boolean cancelled = false;

        public DelayedSpellCast(SpellCastEvent spellCast) {
            this.spellCast = spellCast;
            this.spell = spellCast.getSpell();
            this.livingEntity = spellCast.getCaster();
            this.prevLoc = this.livingEntity.getLocation().clone();
            this.taskId = Spell.this.scheduleDelayedTask(this, spellCast.getCastTime());
            Spell.this.registerEvents(this);
        }

        @Override
        public void run() {
            if (!this.cancelled && this.livingEntity.isValid() && !this.livingEntity.isDead()) {
                Location currLoc = this.livingEntity.getLocation();
                double motionToleranceX = 0.2;
                double motionToleranceY = 0.2;
                double motionToleranceZ = 0.2;
                if (!Spell.this.interruptOnMove || Math.abs(currLoc.getX() - this.prevLoc.getX()) < motionToleranceX && Math.abs(currLoc.getY() - this.prevLoc.getY()) < motionToleranceY && Math.abs(currLoc.getZ() - this.prevLoc.getZ()) < motionToleranceZ) {
                    if (!this.spell.hasReagents(this.livingEntity, Spell.this.reagents)) {
                        this.spellCast.setSpellCastState(SpellCastState.MISSING_REAGENTS);
                    }
                    this.spell.handleCast(this.spellCast);
                } else {
                    this.interrupt();
                }
            }
            Spell.this.unregisterEvents(this);
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onDamage(EntityDamageEvent event) {
            if (!Spell.this.interruptOnDamage) {
                return;
            }
            if (this.cancelled) {
                return;
            }
            if (!event.getEntity().equals(this.livingEntity)) {
                return;
            }
            this.cancelled = true;
            MagicSpells.cancelTask(this.taskId);
            this.interrupt();
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onSpellCast(SpellCastEvent event) {
            if (!Spell.this.interruptOnCast) {
                return;
            }
            if (this.cancelled) {
                return;
            }
            if (event.getSpell() instanceof PassiveSpell) {
                return;
            }
            if (!event.getCaster().equals(this.livingEntity)) {
                return;
            }
            this.cancelled = true;
            MagicSpells.cancelTask(this.taskId);
            this.interrupt();
        }

        @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
        public void onTeleport(PlayerTeleportEvent event) {
            if (!Spell.this.interruptOnTeleport) {
                return;
            }
            if (this.cancelled) {
                return;
            }
            if (!event.getPlayer().equals(this.livingEntity)) {
                return;
            }
            this.cancelled = true;
            MagicSpells.cancelTask(this.taskId);
            this.interrupt();
        }

        private void interrupt() {
            Spell.this.sendMessage(Spell.this.strInterrupted, this.livingEntity, null);
            if (Spell.this.spellOnInterrupt != null) {
                Spell.this.spellOnInterrupt.castSpell(this.livingEntity, SpellCastState.NORMAL, this.spellCast.getPower(), null);
            }
        }
    }

    public static class SpellCastResult {
        public SpellCastState state;
        public PostCastAction action;

        public SpellCastResult(SpellCastState state, PostCastAction action) {
            this.state = state;
            this.action = action;
        }
    }

    public static enum PostCastAction {
        HANDLE_NORMALLY(true, true, true),
        ALREADY_HANDLED(false, false, false),
        NO_MESSAGES(true, true, false),
        NO_REAGENTS(true, false, true),
        NO_COOLDOWN(false, true, true),
        MESSAGES_ONLY(false, false, true),
        REAGENTS_ONLY(false, true, false),
        COOLDOWN_ONLY(true, false, false),
        DELAYED(false, false, false);

        private final boolean cooldown;
        private final boolean reagents;
        private final boolean messages;

        private PostCastAction(boolean cooldown, boolean reagents, boolean messages) {
            this.cooldown = cooldown;
            this.reagents = reagents;
            this.messages = messages;
        }

        public boolean setCooldown() {
            return this.cooldown;
        }

        public boolean chargeReagents() {
            return this.reagents;
        }

        public boolean sendMessages() {
            return this.messages;
        }
    }

    public static enum SpellCastState {
        NORMAL,
        ON_COOLDOWN,
        MISSING_REAGENTS,
        CANT_CAST,
        NO_MAGIC_ZONE,
        WRONG_WORLD;

    }
}
