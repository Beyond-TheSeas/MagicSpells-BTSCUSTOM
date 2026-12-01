/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.boss.BarColor
 *  org.bukkit.boss.BarStyle
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 *  org.bukkit.scoreboard.DisplaySlot
 *  org.bukkit.scoreboard.Objective
 */
package com.nisovin.magicspells.util.managers;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.VariableMod;
import com.nisovin.magicspells.util.managers.BossBarManager;
import com.nisovin.magicspells.variables.Variable;
import com.nisovin.magicspells.variables.meta.AbsorptionVariable;
import com.nisovin.magicspells.variables.meta.AltitudeVariable;
import com.nisovin.magicspells.variables.meta.AttributeBaseValueVariable;
import com.nisovin.magicspells.variables.meta.BedCoordXVariable;
import com.nisovin.magicspells.variables.meta.BedCoordYVariable;
import com.nisovin.magicspells.variables.meta.BedCoordZVariable;
import com.nisovin.magicspells.variables.meta.CompassTargetXVariable;
import com.nisovin.magicspells.variables.meta.CompassTargetYVariable;
import com.nisovin.magicspells.variables.meta.CompassTargetZVariable;
import com.nisovin.magicspells.variables.meta.CoordPitchVariable;
import com.nisovin.magicspells.variables.meta.CoordXVariable;
import com.nisovin.magicspells.variables.meta.CoordYVariable;
import com.nisovin.magicspells.variables.meta.CoordYawVariable;
import com.nisovin.magicspells.variables.meta.CoordZVariable;
import com.nisovin.magicspells.variables.meta.CurrentHealthVariable;
import com.nisovin.magicspells.variables.meta.EntityIDVariable;
import com.nisovin.magicspells.variables.meta.ExperienceLevelVariable;
import com.nisovin.magicspells.variables.meta.ExperienceVariable;
import com.nisovin.magicspells.variables.meta.FallDistanceVariable;
import com.nisovin.magicspells.variables.meta.FireTicksVariable;
import com.nisovin.magicspells.variables.meta.FlySpeedVariable;
import com.nisovin.magicspells.variables.meta.FoodLevelVariable;
import com.nisovin.magicspells.variables.meta.HealthScaleVariable;
import com.nisovin.magicspells.variables.meta.LastDamageVariable;
import com.nisovin.magicspells.variables.meta.MaxHealthVariable;
import com.nisovin.magicspells.variables.meta.MaximumAirVariable;
import com.nisovin.magicspells.variables.meta.MaximumNoDamageTicksVariable;
import com.nisovin.magicspells.variables.meta.NoDamageTicksVariable;
import com.nisovin.magicspells.variables.meta.PlayersOnlineVariable;
import com.nisovin.magicspells.variables.meta.RemainingAirVariable;
import com.nisovin.magicspells.variables.meta.SaturationVariable;
import com.nisovin.magicspells.variables.meta.SleepTicksVariable;
import com.nisovin.magicspells.variables.meta.TimestampDaysVariable;
import com.nisovin.magicspells.variables.meta.TimestampHoursVariable;
import com.nisovin.magicspells.variables.meta.TimestampMinutesVariable;
import com.nisovin.magicspells.variables.meta.TimestampSecondsVariable;
import com.nisovin.magicspells.variables.meta.VelocityXVariable;
import com.nisovin.magicspells.variables.meta.VelocityYVariable;
import com.nisovin.magicspells.variables.meta.VelocityZVariable;
import com.nisovin.magicspells.variables.meta.WalkSpeedVariable;
import com.nisovin.magicspells.variables.variabletypes.DistanceToLocationVariable;
import com.nisovin.magicspells.variables.variabletypes.GlobalStringVariable;
import com.nisovin.magicspells.variables.variabletypes.GlobalVariable;
import com.nisovin.magicspells.variables.variabletypes.PlayerStringVariable;
import com.nisovin.magicspells.variables.variabletypes.PlayerVariable;
import com.nisovin.magicspells.variables.variabletypes.SquaredDistanceToLocationVariable;
import com.nisovin.magicspells.variables.variabletypes.StoredHealthScale;
import com.nisovin.magicspells.variables.variabletypes.StoredMaxHealth;
import com.nisovin.magicspells.variables.variabletypes.StoredMetaVariable;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;

public class VariableManager {
    private static final Map<String, Class<? extends Variable>> variableTypes = new HashMap<String, Class<? extends Variable>>();
    private static final Map<String, Variable> metaVariables = new HashMap<String, Variable>();
    private static final Map<String, Variable> variables = new HashMap<String, Variable>();
    private static final Set<String> dirtyPlayerVars = new HashSet<String>();
    private static boolean dirtyGlobalVars = false;
    private static File folder;

    public VariableManager() {
        this.initialize();
    }

    public void addVariableType(String name, Class<? extends Variable> variable) {
        variableTypes.put(name.toLowerCase(), variable);
    }

    public void addVariableType(Class<? extends Variable> variable, String name) {
        variableTypes.put(name.toLowerCase(), variable);
    }

    public void addMetaVariableType(String name, Variable variable) {
        metaVariables.put("meta_" + name.toLowerCase(), variable);
    }

    public void addMetaVariableType(Variable variable, String name) {
        metaVariables.put("meta_" + name.toLowerCase(), variable);
    }

    public Variable getVariableType(String name) {
        Class<? extends Variable> clazz = variableTypes.get(name.toLowerCase());
        if (clazz == null) {
            return null;
        }
        try {
            return clazz.newInstance();
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return null;
        }
    }

    public Map<String, Class<? extends Variable>> getVariableTypes() {
        return variableTypes;
    }

    public Map<String, Variable> getMetaVariables() {
        return metaVariables;
    }

    public Set<String> getDirtyPlayerVariables() {
        return dirtyPlayerVars;
    }

    private void initialize() {
        this.addVariableType("player", PlayerVariable.class);
        this.addVariableType("global", GlobalVariable.class);
        this.addVariableType("globalstring", GlobalStringVariable.class);
        this.addVariableType("distancetolocation", DistanceToLocationVariable.class);
        this.addVariableType("squareddistancetolocation", SquaredDistanceToLocationVariable.class);
        this.addVariableType("playerstring", PlayerStringVariable.class);
        this.addMetaVariableType("location_x", new CoordXVariable());
        this.addMetaVariableType("location_y", new CoordYVariable());
        this.addMetaVariableType("location_z", new CoordZVariable());
        this.addMetaVariableType("location_pitch", new CoordPitchVariable());
        this.addMetaVariableType("location_yaw", new CoordYawVariable());
        this.addMetaVariableType("saturation", new SaturationVariable());
        this.addMetaVariableType("experience_level", new ExperienceLevelVariable());
        this.addMetaVariableType("experience_points", new ExperienceVariable());
        this.addMetaVariableType("remaining_air", new RemainingAirVariable());
        this.addMetaVariableType("max_air", new MaximumAirVariable());
        this.addMetaVariableType("fly_speed", new FlySpeedVariable());
        this.addMetaVariableType("walk_speed", new WalkSpeedVariable());
        this.addMetaVariableType("food_level", new FoodLevelVariable());
        this.addMetaVariableType("entity_id", new EntityIDVariable());
        this.addMetaVariableType("fire_ticks", new FireTicksVariable());
        this.addMetaVariableType("fall_distance", new FallDistanceVariable());
        this.addMetaVariableType("players_online", new PlayersOnlineVariable());
        this.addMetaVariableType("max_health", new MaxHealthVariable());
        this.addMetaVariableType("health_scale", new HealthScaleVariable());
        this.addMetaVariableType("compass_target_x", new CompassTargetXVariable());
        this.addMetaVariableType("compass_target_y", new CompassTargetYVariable());
        this.addMetaVariableType("compass_target_z", new CompassTargetZVariable());
        this.addMetaVariableType("velocity_x", new VelocityXVariable());
        this.addMetaVariableType("velocity_y", new VelocityYVariable());
        this.addMetaVariableType("velocity_z", new VelocityZVariable());
        this.addMetaVariableType("no_damage_ticks", new NoDamageTicksVariable());
        this.addMetaVariableType("max_no_damage_ticks", new MaximumNoDamageTicksVariable());
        this.addMetaVariableType("last_damage", new LastDamageVariable());
        this.addMetaVariableType("sleep_ticks", new SleepTicksVariable());
        this.addMetaVariableType("bed_location_x", new BedCoordXVariable());
        this.addMetaVariableType("bed_location_y", new BedCoordYVariable());
        this.addMetaVariableType("bed_location_z", new BedCoordZVariable());
        this.addMetaVariableType("altitude", new AltitudeVariable());
        this.addMetaVariableType("absorption", new AbsorptionVariable());
        this.addMetaVariableType("timestamp_days", new TimestampDaysVariable());
        this.addMetaVariableType("timestamp_hours", new TimestampHoursVariable());
        this.addMetaVariableType("timestamp_minutes", new TimestampMinutesVariable());
        this.addMetaVariableType("timestamp_seconds", new TimestampSecondsVariable());
        this.addMetaVariableType("current_health", new CurrentHealthVariable());
        this.addMetaVariableType("attribute_generic_max_health_base", new AttributeBaseValueVariable("GENERIC_MAX_HEALTH"));
        this.addMetaVariableType("attribute_generic_follow_range_base", new AttributeBaseValueVariable("GENERIC_FOLLOW_RANGE"));
        this.addMetaVariableType("attribute_generic_knockback_resistance_base", new AttributeBaseValueVariable("GENERIC_KNOCKBACK_RESISTANCE"));
        this.addMetaVariableType("attribute_generic_movement_speed_base", new AttributeBaseValueVariable("GENERIC_MOVEMENT_SPEED"));
        this.addMetaVariableType("attribute_generic_flying_speed_base", new AttributeBaseValueVariable("GENERIC_FLYING_SPEED"));
        this.addMetaVariableType("attribute_generic_attack_damage_base", new AttributeBaseValueVariable("GENERIC_ATTACK_DAMAGE"));
        this.addMetaVariableType("attribute_generic_attack_knockback_base", new AttributeBaseValueVariable("GENERIC_ATTACK_KNOCKBACK"));
        this.addMetaVariableType("attribute_generic_attack_speed_base", new AttributeBaseValueVariable("GENERIC_ATTACK_SPEED"));
        this.addMetaVariableType("attribute_generic_armor_base", new AttributeBaseValueVariable("GENERIC_ARMOR"));
        this.addMetaVariableType("attribute_generic_armor_toughness_base", new AttributeBaseValueVariable("GENERIC_ARMOR_TOUGHNESS"));
        this.addMetaVariableType("attribute_generic_luck_base", new AttributeBaseValueVariable("GENERIC_LUCK"));
        this.addVariable("stored_attribute_generic_attack_damage_base", new StoredMetaVariable("GENERIC_ATTACK_DAMAGE"));
        this.addVariable("stored_health_scale", new StoredHealthScale());
        this.addVariable("stored_max_health", new StoredMaxHealth());
    }

    public void loadVariables(ConfigurationSection section) {
        if (section == null) {
            variables.putAll(this.getMetaVariables());
            folder = new File(MagicSpells.getInstance().getDataFolder(), "vars");
            if (!folder.exists()) {
                folder.mkdir();
            }
            this.loadGlobalVariables();
            for (Player player : Bukkit.getOnlinePlayers()) {
                this.loadPlayerVariables(player.getName(), Util.getUniqueId(player));
                this.loadBossBars(player);
                this.loadExpBar(player);
            }
            MagicSpells.scheduleRepeatingTask(() -> {
                if (dirtyGlobalVars) {
                    this.saveGlobalVariables();
                }
                if (!dirtyPlayerVars.isEmpty()) {
                    this.saveAllPlayerVariables();
                }
            }, 1200, 1200);
            return;
        }
        for (String var : section.getKeys(false)) {
            ConfigurationSection varSection = section.getConfigurationSection(var);
            String path = var + ".";
            String type = section.getString(path + "type", "global");
            double def = section.getDouble(path + "default", 0.0);
            double min = section.getDouble(path + "min", 0.0);
            double max = section.getDouble(path + "max", Double.MAX_VALUE);
            boolean perm = section.getBoolean(path + "permanent", true);
            Variable variable = this.getVariableType(type);
            if (variable == null) {
                MagicSpells.error("Variable '" + var + "' has an invalid variable type defined: " + type);
                continue;
            }
            String scoreName = section.getString(path + "scoreboard-title", null);
            String scorePos = section.getString(path + "scoreboard-position", null);
            Objective objective = null;
            if (scoreName != null && scorePos != null) {
                String objName = "MSV_" + var;
                if (objName.length() > 16) {
                    objName = objName.substring(0, 16);
                }
                if ((objective = Bukkit.getScoreboardManager().getMainScoreboard().getObjective(objName)) != null) {
                    objective.unregister();
                    objective = null;
                }
                objective = Bukkit.getScoreboardManager().getMainScoreboard().registerNewObjective(objName, objName);
                objective.setDisplayName(Util.colorize(scoreName));
                if (scorePos.equalsIgnoreCase("nameplate")) {
                    objective.setDisplaySlot(DisplaySlot.BELOW_NAME);
                } else if (scorePos.equalsIgnoreCase("playerlist")) {
                    objective.setDisplaySlot(DisplaySlot.PLAYER_LIST);
                } else {
                    objective.setDisplaySlot(DisplaySlot.SIDEBAR);
                }
            }
            boolean expBar = section.getBoolean(path + "exp-bar", false);
            String bossBarTitle = null;
            BarStyle bossBarStyle = null;
            BarColor bossBarColor = null;
            String bossBarNamespaceKey = null;
            if (section.isString(path + "boss-bar")) {
                bossBarTitle = section.getString(path + "boss-bar");
            } else {
                ConfigurationSection bossBar = section.getConfigurationSection(path + "boss-bar");
                if (bossBar != null) {
                    bossBarTitle = bossBar.getString("title");
                    String style = bossBar.getString("style");
                    String color = bossBar.getString("color");
                    if (style != null) {
                        try {
                            bossBarStyle = BarStyle.valueOf((String)style.toUpperCase());
                        }
                        catch (IllegalArgumentException ignored) {
                            MagicSpells.error("Variable '" + var + "' has an invalid bossBar style defined: '" + style + "'");
                        }
                    }
                    if (color != null) {
                        try {
                            bossBarColor = BarColor.valueOf((String)color.toUpperCase());
                        }
                        catch (IllegalArgumentException ignored) {
                            MagicSpells.error("Variable '" + var + "' has an invalid bossBar color defined: '" + color + "'");
                        }
                    }
                    bossBarNamespaceKey = bossBar.getString("namespace-key");
                    if (!MagicSpells.getBossBarManager().isNameSpaceKey(bossBarNamespaceKey)) {
                        MagicSpells.error("Variable '" + var + "' has an invalid bossBar namespace-key defined: '" + bossBarNamespaceKey + "'");
                    }
                }
            }
            if (bossBarStyle == null) {
                bossBarStyle = BarStyle.SOLID;
            }
            if (bossBarColor == null) {
                bossBarColor = BarColor.PURPLE;
            }
            if (bossBarNamespaceKey == null || bossBarNamespaceKey.isEmpty()) {
                bossBarNamespaceKey = MagicSpells.getBossBarManager().getNamespaceKeyVariable();
            }
            variable.init(def, min, max, perm, objective, expBar, bossBarTitle, bossBarStyle, bossBarColor, bossBarNamespaceKey);
            variable.loadExtraData(varSection);
            variables.put(var, variable);
            MagicSpells.debug(2, "Loaded variable " + var);
        }
        MagicSpells.debug(1, variables.size() + " variables loaded!");
        variables.putAll(this.getMetaVariables());
        folder = new File(MagicSpells.getInstance().getDataFolder(), "vars");
        if (!folder.exists()) {
            folder.mkdir();
        }
        this.loadGlobalVariables();
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.loadPlayerVariables(player.getName(), Util.getUniqueId(player));
            this.loadBossBars(player);
            this.loadExpBar(player);
        }
        MagicSpells.scheduleRepeatingTask(() -> {
            if (dirtyGlobalVars) {
                this.saveGlobalVariables();
            }
            if (!dirtyPlayerVars.isEmpty()) {
                this.saveAllPlayerVariables();
            }
        }, 1200, 1200);
    }

    public boolean addVariable(String name, Variable variable) {
        return variables.put(name, variable) != null;
    }

    public Map<String, Variable> getVariables() {
        return variables;
    }

    public void set(String variable, Player player, double amount) {
        this.set(variable, player.getName(), amount);
    }

    public void set(String variable, String player, double amount) {
        Variable var = variables.get(variable);
        if (var == null) {
            return;
        }
        var.set(player, amount);
        this.updateBossBar(var, player);
        this.updateExpBar(var, player);
        if (!var.isPermanent()) {
            return;
        }
        if (var instanceof PlayerVariable) {
            dirtyPlayerVars.add(player);
        } else if (var instanceof GlobalVariable) {
            dirtyGlobalVars = true;
        } else if (var instanceof GlobalStringVariable) {
            dirtyGlobalVars = true;
        }
    }

    public void set(String variable, Player player, String amount) {
        this.set(variable, player.getName(), amount);
    }

    public void set(String variable, String player, String amount) {
        Variable var = variables.get(variable);
        if (var == null) {
            return;
        }
        var.parseAndSet(player, amount);
        this.updateBossBar(var, player);
        this.updateExpBar(var, player);
        if (!var.isPermanent()) {
            return;
        }
        if (var instanceof PlayerVariable) {
            dirtyPlayerVars.add(player);
        } else if (var instanceof GlobalVariable) {
            dirtyGlobalVars = true;
        } else if (var instanceof GlobalStringVariable) {
            dirtyGlobalVars = true;
        }
    }

    public double getValue(String variable, Player player) {
        Variable var = variables.get(variable);
        if (var != null) {
            return var.getValue(player);
        }
        return 0.0;
    }

    public String getStringValue(String variable, Player player) {
        Variable var = variables.get(variable);
        if (var != null) {
            return var.getStringValue(player);
        }
        return "0.0";
    }

    public double getValue(String variable, String player) {
        Variable var = variables.get(variable);
        if (var != null) {
            return var.getValue(player);
        }
        return 0.0;
    }

    public String getStringValue(String variable, String player) {
        Variable var = variables.get(variable);
        if (var != null) {
            return var.getStringValue(player);
        }
        return "0.0";
    }

    public Variable getVariable(String name) {
        return variables.get(name);
    }

    public void reset(String variable, Player player) {
        Variable var = variables.get(variable);
        if (var == null) {
            return;
        }
        var.reset(player);
        this.updateBossBar(var, player != null ? player.getName() : "");
        this.updateExpBar(var, player != null ? player.getName() : "");
        if (!var.isPermanent()) {
            return;
        }
        if (var instanceof PlayerVariable) {
            dirtyPlayerVars.add(player != null ? player.getName() : "");
        } else if (var instanceof GlobalVariable) {
            dirtyGlobalVars = true;
        } else if (var instanceof GlobalStringVariable) {
            dirtyGlobalVars = true;
        }
    }

    public void updateBossBar(Variable var, String player) {
        if (var == null) {
            return;
        }
        if (var.isDisplayedOnExpBar()) {
            return;
        }
        if (var.getBossBarTitle() == null) {
            return;
        }
        if (player == null || player.isEmpty()) {
            return;
        }
        if (var instanceof GlobalVariable || var instanceof GlobalStringVariable) {
            double pct = var.getValue("") / var.getMaxValue();
            for (Player pl : Bukkit.getOnlinePlayers()) {
                BossBarManager.Bar bar;
                if (pl == null || !pl.isValid() || (bar = MagicSpells.getBossBarManager().getBar(pl, var.getBossBarNamespacedKey())) == null) continue;
                bar.set(var.getBossBarTitle(), pct, var.getBossBarStyle(), var.getBossBarColor());
            }
            return;
        }
        if (var instanceof PlayerVariable) {
            Player pl = PlayerNameUtils.getPlayerExact(player);
            if (pl == null) {
                return;
            }
            BossBarManager.Bar bar = MagicSpells.getBossBarManager().getBar(pl, var.getBossBarNamespacedKey());
            if (bar == null) {
                return;
            }
            bar.set(var.getBossBarTitle(), var.getValue(pl) / var.getMaxValue(), var.getBossBarStyle(), var.getBossBarColor());
        }
    }

    public void updateExpBar(Variable var, String player) {
        if (var == null) {
            return;
        }
        if (var.isDisplayedOnExpBar()) {
            return;
        }
        if (player == null || player.isEmpty()) {
            return;
        }
        if (var instanceof GlobalVariable) {
            double pct = var.getValue("") / var.getMaxValue();
            Util.forEachPlayerOnline(p -> MagicSpells.getVolatileCodeHandler().setExperienceBar((Player)p, (int)var.getValue(""), (float)pct));
            return;
        }
        if (var instanceof PlayerVariable) {
            Player p2 = PlayerNameUtils.getPlayerExact(player);
            if (p2 == null) {
                return;
            }
            MagicSpells.getVolatileCodeHandler().setExperienceBar(p2, (int)var.getValue(p2), (float)(var.getValue(p2) / var.getMaxValue()));
        }
    }

    public void loadGlobalVariables() {
        File file = new File(folder, "GLOBAL.txt");
        if (!file.exists()) {
            dirtyGlobalVars = false;
            return;
        }
        try {
            Scanner scanner = new Scanner(file);
            while (scanner.hasNext()) {
                String line = scanner.nextLine().trim();
                if (line.isEmpty()) continue;
                String[] s = line.split("=", 2);
                Variable variable = variables.get(s[0]);
                if (variable instanceof GlobalVariable && variable.isPermanent()) {
                    variable.parseAndSet("", s[1]);
                    continue;
                }
                if (!(variable instanceof GlobalStringVariable) || !variable.isPermanent()) continue;
                variable.parseAndSet("", s[1]);
            }
            scanner.close();
        }
        catch (Exception e) {
            MagicSpells.error("ERROR LOADING GLOBAL VARIABLES");
            MagicSpells.handleException(e);
        }
        dirtyGlobalVars = false;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void saveGlobalVariables() {
        File file = new File(folder, "GLOBAL.txt");
        if (file.exists()) {
            file.delete();
        }
        ArrayList<String> lines = new ArrayList<String>();
        for (String string : variables.keySet()) {
            String val;
            Variable variable = variables.get(string);
            if (!(variable instanceof GlobalVariable) && !(variable instanceof GlobalStringVariable) || !variable.isPermanent() || (val = variable.getStringValue("")).equals(variable.getDefaultStringValue())) continue;
            lines.add(string + '=' + Util.flattenLineBreaks(val));
        }
        if (lines.isEmpty()) {
            dirtyGlobalVars = false;
            return;
        }
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(file, false));
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            writer.flush();
        }
        catch (Exception exception) {
            MagicSpells.error("ERROR SAVING GLOBAL VARIABLES");
            MagicSpells.handleException(exception);
        }
        finally {
            if (writer != null) {
                try {
                    writer.close();
                }
                catch (Exception exception) {}
            }
        }
        dirtyGlobalVars = false;
    }

    public void loadPlayerVariables(String player, String uniqueId) {
        File file2;
        File file = new File(folder, "PLAYER_" + uniqueId + ".txt");
        if (!file.exists() && (file2 = new File(folder, "PLAYER_" + player + ".txt")).exists()) {
            file2.renameTo(file);
        }
        if (!file.exists()) {
            dirtyPlayerVars.remove(player);
            return;
        }
        try {
            Scanner scanner = new Scanner(file);
            while (scanner.hasNext()) {
                String[] s;
                Variable variable;
                String line = scanner.nextLine().trim();
                if (line.isEmpty() || !((variable = variables.get((s = line.split("=", 2))[0])) instanceof PlayerVariable) || !variable.isPermanent()) continue;
                variable.parseAndSet(player, s[1]);
            }
            scanner.close();
        }
        catch (Exception e) {
            MagicSpells.error("ERROR LOADING PLAYER VARIABLES FOR " + player);
            MagicSpells.handleException(e);
        }
        dirtyPlayerVars.remove(player);
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public void savePlayerVariables(String player, String uniqueId) {
        File file = new File(folder, "PLAYER_" + player + ".txt");
        if (file.exists()) {
            file.delete();
        }
        if ((file = new File(folder, "PLAYER_" + uniqueId + ".txt")).exists()) {
            file.delete();
        }
        ArrayList<String> lines = new ArrayList<String>();
        for (String string : variables.keySet()) {
            String val;
            Variable variable = variables.get(string);
            if (!(variable instanceof PlayerVariable) || !variable.isPermanent() || (val = variable.getStringValue(player)).equals(variable.getDefaultStringValue())) continue;
            lines.add(string + '=' + Util.flattenLineBreaks(val));
        }
        if (lines.isEmpty()) {
            dirtyPlayerVars.remove(player);
            return;
        }
        BufferedWriter writer = null;
        try {
            writer = new BufferedWriter(new FileWriter(file, false));
            for (String line : lines) {
                writer.write(line);
                writer.newLine();
            }
            writer.flush();
        }
        catch (Exception exception) {
            MagicSpells.error("ERROR SAVING PLAYER VARIABLES FOR " + player);
            MagicSpells.handleException(exception);
        }
        finally {
            if (writer != null) {
                try {
                    writer.close();
                }
                catch (Exception exception) {
                    DebugHandler.debugGeneral(exception);
                }
            }
        }
        dirtyPlayerVars.remove(player);
    }

    public void saveAllPlayerVariables() {
        for (String playerName : new HashSet<String>(dirtyPlayerVars)) {
            String uid = Util.getUniqueId(playerName);
            if (uid == null) continue;
            this.savePlayerVariables(playerName, uid);
        }
    }

    public void loadBossBars(Player player) {
        for (Variable var : variables.values()) {
            if (var.getBossBarTitle() == null) continue;
            MagicSpells.getBossBarManager().getBar(player, var.getBossBarNamespacedKey()).set(var.getBossBarTitle(), var.getValue(player) / var.getMaxValue(), var.getBossBarStyle(), var.getBossBarColor());
        }
    }

    public void loadExpBar(Player player) {
        for (Variable var : variables.values()) {
            if (var.isDisplayedOnExpBar()) continue;
            MagicSpells.getVolatileCodeHandler().setExperienceBar(player, (int)var.getValue(player), (float)(var.getValue(player) / var.getMaxValue()));
            break;
        }
    }

    public void disable() {
        if (dirtyGlobalVars) {
            this.saveGlobalVariables();
        }
        if (!dirtyPlayerVars.isEmpty()) {
            this.saveAllPlayerVariables();
        }
        variables.clear();
    }

    public String processVariableMods(String var, VariableMod mod, Player playerToMod, Player caster, Player target) {
        Variable variable = this.getVariable(var);
        if (variable == null) {
            return "0";
        }
        if (mod == null) {
            return "0";
        }
        if (playerToMod == null) {
            return "0";
        }
        VariableMod.Operation op = mod.getOperation();
        if (op.equals((Object)VariableMod.Operation.SET) && (variable instanceof PlayerStringVariable || variable instanceof GlobalStringVariable)) {
            String value = mod.getStringValue(caster, target);
            if (value.equals(variable.getDefaultStringValue())) {
                this.reset(var, playerToMod);
            } else {
                this.set(var, playerToMod, value);
            }
            return value;
        }
        double value = op.applyTo(variable.getValue(playerToMod), mod.getValue(caster, target));
        if (value == variable.getDefaultValue()) {
            this.reset(var, playerToMod);
        } else {
            this.set(var, playerToMod, value);
        }
        return Double.toString(value);
    }
}

