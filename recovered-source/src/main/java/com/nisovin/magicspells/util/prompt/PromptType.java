/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.conversations.Prompt
 */
package com.nisovin.magicspells.util.prompt;

import com.nisovin.magicspells.util.prompt.MagicEnumSetPrompt;
import com.nisovin.magicspells.util.prompt.MagicFixedSetPrompt;
import com.nisovin.magicspells.util.prompt.MagicRegexPrompt;
import java.util.HashMap;
import java.util.Map;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.conversations.Prompt;

public enum PromptType {
    REGEX_PROMPT(new String[]{"regex"}){

        @Override
        public Prompt constructPrompt(ConfigurationSection section) {
            return MagicRegexPrompt.fromConfigSection(section);
        }
    }
    ,
    FIXED_SET_PROMOT(new String[]{"fixed-set"}){

        @Override
        public Prompt constructPrompt(ConfigurationSection section) {
            return MagicFixedSetPrompt.fromConfigSection(section);
        }
    }
    ,
    ENUM_SET_PROMPT(new String[]{"enum"}){

        @Override
        public Prompt constructPrompt(ConfigurationSection section) {
            return MagicEnumSetPrompt.fromConfigSection(section);
        }

        @Override
        public void unload() {
            MagicEnumSetPrompt.unload();
        }
    };

    private final String[] labels;
    private static boolean initialized;
    private static Map<String, PromptType> nameMap;

    private PromptType(String ... names) {
        this.labels = names;
    }

    public abstract Prompt constructPrompt(ConfigurationSection var1);

    public void unload() {
    }

    public static void unloadDestructPromptData() {
        for (PromptType type : PromptType.values()) {
            type.unload();
        }
    }

    private static void initialize() {
        if (initialized) {
            return;
        }
        nameMap = new HashMap<String, PromptType>();
        for (PromptType type : PromptType.values()) {
            for (String name : type.labels) {
                nameMap.put(name.toLowerCase(), type);
            }
        }
        initialized = true;
    }

    public static PromptType getPromptType(String label) {
        if (!initialized) {
            PromptType.initialize();
        }
        return nameMap.get(label.toLowerCase());
    }

    static {
        initialized = false;
        nameMap = null;
    }
}

