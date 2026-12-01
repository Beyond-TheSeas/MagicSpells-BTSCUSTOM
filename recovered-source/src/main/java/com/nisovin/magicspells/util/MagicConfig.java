/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.configuration.file.YamlConfiguration
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import java.io.File;
import java.io.FilenameFilter;
import java.util.List;
import java.util.Set;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

public class MagicConfig {
    private static final FilenameFilter FILENAME_FILTER = (dir, name) -> name.startsWith("spell") && name.endsWith(".yml");
    private static final FilenameFilter DIRECTORY_FILTER = (dir, name) -> name.startsWith("spells");
    private YamlConfiguration mainConfig;

    public MagicConfig() {
        try {
            File zonesConfigFile;
            File manaConfigFile;
            File generalConfigFile;
            File folder = MagicSpells.getInstance().getDataFolder();
            this.mainConfig = new YamlConfiguration();
            if (!this.mainConfig.contains("general")) {
                this.mainConfig.createSection("general");
            }
            if (!this.mainConfig.contains("mana")) {
                this.mainConfig.createSection("mana");
            }
            if (!this.mainConfig.contains("spells")) {
                this.mainConfig.createSection("spells");
            }
            if ((generalConfigFile = new File(folder, "general.yml")).exists()) {
                YamlConfiguration generalConfig = new YamlConfiguration();
                try {
                    generalConfig.load(generalConfigFile);
                    Set keys2 = generalConfig.getKeys(true);
                    for (Object key : keys2) {
                        this.mainConfig.set("general." + (String)key, generalConfig.get((String)key));
                    }
                }
                catch (Exception e) {
                    MagicSpells.error("Error loading config file general.yml");
                    MagicSpells.handleException(e);
                }
            }
            if ((manaConfigFile = new File(folder, "mana.yml")).exists()) {
                YamlConfiguration manaConfig = new YamlConfiguration();
                try {
                    manaConfig.load(manaConfigFile);
                    Set keys3 = manaConfig.getKeys(true);
                    for (String key : keys3) {
                        this.mainConfig.set("mana." + key, manaConfig.get(key));
                    }
                }
                catch (Exception e) {
                    MagicSpells.error("Error loading config file mana.yml");
                    MagicSpells.handleException(e);
                }
            }
            if ((zonesConfigFile = new File(folder, "zones.yml")).exists()) {
                File[] zonesConfig = new YamlConfiguration();
                try {
                    zonesConfig.load(zonesConfigFile);
                    Set keys4 = zonesConfig.getKeys(true);
                    for (String key : keys4) {
                        this.mainConfig.set("no-magic-zones." + key, zonesConfig.get(key));
                    }
                }
                catch (Exception e) {
                    MagicSpells.error("Error loading config file zones.yml");
                    MagicSpells.handleException(e);
                }
            }
            for (File directoryFile : folder.listFiles(DIRECTORY_FILTER)) {
                if (!directoryFile.isDirectory()) continue;
                for (File spellConfigFile : directoryFile.listFiles(FILENAME_FILTER)) {
                    this.loadSpellFiles(spellConfigFile);
                }
            }
            for (File spellConfigFile : folder.listFiles(FILENAME_FILTER)) {
                this.loadSpellFiles(spellConfigFile);
            }
            File spellConfigsFolder = new File(folder, "spellconfigs");
            if (spellConfigsFolder.exists()) {
                this.loadSpellConfigs(spellConfigsFolder);
            }
        }
        catch (Exception ex) {
            MagicSpells.handleException(ex);
        }
    }

    private void loadSpellFiles(File spellConfigFile) {
        YamlConfiguration spellConfig = new YamlConfiguration();
        try {
            spellConfig.load(spellConfigFile);
            Set keys2 = spellConfig.getKeys(false);
            for (String key : keys2) {
                if (this.initSection("magic-items", key, spellConfig) || this.initSection("variables", key, spellConfig) || this.initSection("recipes", key, spellConfig) || this.initSection("modifiers", key, spellConfig)) continue;
                this.mainConfig.set("spells." + key, spellConfig.get(key));
            }
        }
        catch (Exception e) {
            MagicSpells.error("Error loading config file " + spellConfigFile.getName());
            MagicSpells.handleException(e);
        }
    }

    private boolean initSection(String name, String key, YamlConfiguration spellConfig) {
        if (!key.equals(name)) {
            return false;
        }
        ConfigurationSection sec = this.mainConfig.getConfigurationSection("general." + name);
        if (sec == null) {
            sec = this.mainConfig.createSection("general." + name);
        }
        for (String sectionKey : spellConfig.getConfigurationSection(name).getKeys(false)) {
            sec.set(sectionKey, spellConfig.get(name + "." + sectionKey));
        }
        return true;
    }

    private void loadSpellConfigs(File folder) {
        File[] files;
        for (File file : files = folder.listFiles()) {
            if (file.isDirectory()) {
                this.loadSpellConfigs(file);
                continue;
            }
            if (!file.getName().endsWith(".yml")) continue;
            String name = file.getName().replace(".yml", "");
            YamlConfiguration conf = new YamlConfiguration();
            try {
                conf.load(file);
                for (String key : conf.getKeys(false)) {
                    this.mainConfig.set("spells." + name + '.' + key, conf.get(key));
                }
            }
            catch (Exception e) {
                MagicSpells.error("Error reading spell config file: " + file.getName());
                e.printStackTrace();
            }
        }
    }

    public boolean isLoaded() {
        return this.mainConfig.contains("general") && this.mainConfig.contains("spells");
    }

    public boolean contains(String path) {
        return this.mainConfig.contains(path);
    }

    public int getInt(String path, int def) {
        return this.mainConfig.getInt(path, def);
    }

    public long getLong(String path, long def) {
        return this.mainConfig.getLong(path, def);
    }

    public double getDouble(String path, double def) {
        if (this.mainConfig.contains(path) && this.mainConfig.isInt(path)) {
            return this.mainConfig.getInt(path);
        }
        return this.mainConfig.getDouble(path, def);
    }

    public boolean getBoolean(String path, boolean def) {
        return this.mainConfig.getBoolean(path, def);
    }

    public boolean isString(String path) {
        return this.mainConfig.contains(path) && this.mainConfig.isString(path);
    }

    public String getString(String path, String def) {
        if (!this.mainConfig.contains(path)) {
            return def;
        }
        return this.mainConfig.get(path).toString();
    }

    public boolean isList(String path) {
        return this.mainConfig.contains(path) && this.mainConfig.isList(path);
    }

    public List<Integer> getIntList(String path, List<Integer> def) {
        if (!this.mainConfig.contains(path)) {
            return def;
        }
        List l = this.mainConfig.getIntegerList(path);
        if (l != null) {
            return l;
        }
        return def;
    }

    public List<Byte> getByteList(String path, List<Byte> def) {
        if (!this.mainConfig.contains(path)) {
            return def;
        }
        List l = this.mainConfig.getByteList(path);
        if (l != null) {
            return l;
        }
        return def;
    }

    public List<String> getStringList(String path, List<String> def) {
        if (!this.mainConfig.contains(path)) {
            return def;
        }
        List l = this.mainConfig.getStringList(path);
        if (l != null) {
            return l;
        }
        return def;
    }

    public List<?> getList(String path, List<?> def) {
        if (!this.mainConfig.contains(path)) {
            return def;
        }
        List l = this.mainConfig.getList(path);
        if (l != null) {
            return l;
        }
        return def;
    }

    public Set<String> getKeys(String path) {
        if (!this.mainConfig.contains(path)) {
            return null;
        }
        if (!this.mainConfig.isConfigurationSection(path)) {
            return null;
        }
        return this.mainConfig.getConfigurationSection(path).getKeys(false);
    }

    public boolean isSection(String path) {
        return this.mainConfig.contains(path) && this.mainConfig.isConfigurationSection(path);
    }

    public ConfigurationSection getSection(String path) {
        if (this.mainConfig.contains(path)) {
            return this.mainConfig.getConfigurationSection(path);
        }
        return null;
    }

    public Set<String> getSpellKeys() {
        if (this.mainConfig == null) {
            return null;
        }
        if (!this.mainConfig.contains("spells")) {
            return null;
        }
        if (!this.mainConfig.isConfigurationSection("spells")) {
            return null;
        }
        return this.mainConfig.getConfigurationSection("spells").getKeys(false);
    }
}

