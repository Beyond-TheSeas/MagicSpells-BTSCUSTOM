/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.conversations.ConversationContext
 *  org.bukkit.conversations.FixedSetPrompt
 *  org.bukkit.conversations.Prompt
 */
package com.nisovin.magicspells.util.prompt;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.prompt.MagicPromptResponder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.FixedSetPrompt;
import org.bukkit.conversations.Prompt;

public class MagicEnumSetPrompt
extends FixedSetPrompt {
    private static Map<String, List<String>> enumToNames = null;
    private static boolean initialized = false;
    private String promptText;
    private MagicPromptResponder responder;

    public MagicEnumSetPrompt(List<String> options) {
        super(new String[0]);
        this.fixedSet = new ArrayList<String>(options);
    }

    public MagicEnumSetPrompt(String ... options) {
        super(options);
    }

    private static void initializeEnumToNameMap() {
        if (initialized) {
            return;
        }
        if (enumToNames == null) {
            enumToNames = new ConcurrentHashMap<String, List<String>>();
        }
        initialized = true;
    }

    public static void unload() {
        if (!initialized) {
            return;
        }
        enumToNames.clear();
        initialized = false;
    }

    public String getPromptText(ConversationContext context) {
        return this.promptText;
    }

    protected Prompt acceptValidatedInput(ConversationContext context, String input) {
        return this.responder.acceptValidatedInput(context, input);
    }

    public static MagicEnumSetPrompt fromConfigSection(ConfigurationSection section) {
        String promptText;
        Class<?> enumClass;
        String enumClassName = section.getString("enum-class");
        try {
            enumClass = Class.forName(enumClassName);
            if (!enumClass.isEnum()) {
                throw new ClassCastException(enumClass.getName() + " is not an enum!");
            }
        }
        catch (ClassNotFoundException e) {
            MagicSpells.error("Error trying to produce MagicEnumSetPrompt");
            e.printStackTrace();
            return null;
        }
        List<String> parsedValues = MagicEnumSetPrompt.getEnumValues(enumClass);
        MagicEnumSetPrompt ret = new MagicEnumSetPrompt(parsedValues);
        ret.responder = new MagicPromptResponder(section);
        ret.promptText = promptText = section.getString("prompt-text", "");
        return ret;
    }

    private static List<String> getEnumValues(Class<? extends Enum<?>> clazz) {
        MagicEnumSetPrompt.initializeEnumToNameMap();
        if (!enumToNames.containsKey(clazz.getName())) {
            Enum<?>[] values2 = clazz.getEnumConstants();
            if (values2 == null || values2.length == 0) {
                enumToNames.put(clazz.getName(), new ArrayList());
            } else {
                ArrayList<String> parsedValues = new ArrayList<String>();
                for (Enum<?> e : values2) {
                    parsedValues.add(e.name());
                }
                enumToNames.put(clazz.getName(), parsedValues);
            }
        }
        return new ArrayList<String>((Collection)enumToNames.get(clazz.getName()));
    }
}

