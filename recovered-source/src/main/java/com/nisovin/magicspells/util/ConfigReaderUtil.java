/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.conversations.ConversationFactory
 *  org.bukkit.conversations.ConversationPrefix
 *  org.bukkit.conversations.Prompt
 *  org.bukkit.plugin.Plugin
 */
package com.nisovin.magicspells.util;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.MagicConversationPrefix;
import com.nisovin.magicspells.util.MagicLocation;
import com.nisovin.magicspells.util.prompt.PromptType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.conversations.ConversationFactory;
import org.bukkit.conversations.ConversationPrefix;
import org.bukkit.conversations.Prompt;
import org.bukkit.plugin.Plugin;

public class ConfigReaderUtil {
    public static MagicLocation readLocation(ConfigurationSection section, String path) {
        return ConfigReaderUtil.readLocation(section, path, "world,0,0,0");
    }

    public static MagicLocation readLocation(ConfigurationSection section, String path, String defaultText) {
        MagicLocation ret;
        String s = section.getString(path, defaultText);
        try {
            String[] split = s.split(",");
            String world = split[0];
            double x = Double.parseDouble(split[1]);
            double y = Double.parseDouble(split[2]);
            double z = Double.parseDouble(split[3]);
            float yaw = 0.0f;
            float pitch = 0.0f;
            if (split.length > 4) {
                yaw = Float.parseFloat(split[4]);
            }
            if (split.length > 5) {
                pitch = Float.parseFloat(split[5]);
            }
            ret = new MagicLocation(world, x, y, z, yaw, pitch);
        }
        catch (Exception e) {
            return null;
        }
        return ret;
    }

    public static Prompt readPrompt(ConfigurationSection section) {
        return ConfigReaderUtil.readPrompt(section, Prompt.END_OF_CONVERSATION);
    }

    public static Prompt readPrompt(ConfigurationSection section, Prompt defaultPrompt) {
        if (section == null) {
            return defaultPrompt;
        }
        String type = section.getString("prompt-type");
        PromptType promptType = PromptType.getPromptType(type);
        if (promptType == null) {
            return defaultPrompt;
        }
        return promptType.constructPrompt(section);
    }

    public static ConversationFactory readConversationFactory(ConfigurationSection section) {
        ConversationFactory ret = new ConversationFactory((Plugin)MagicSpells.plugin);
        String prefix = section.getString("prefix", null);
        if (prefix != null && !prefix.isEmpty()) {
            ret = ret.withPrefix((ConversationPrefix)new MagicConversationPrefix(prefix));
        }
        boolean localEcho = section.getBoolean("local-echo", true);
        ret = ret.withLocalEcho(localEcho);
        Prompt firstPrompt = ConfigReaderUtil.readPrompt(section.getConfigurationSection("first-prompt"));
        ret = ret.withFirstPrompt(firstPrompt);
        int timeoutSeconds = section.getInt("timeout-seconds", 30);
        ret = ret.withTimeout(timeoutSeconds);
        String escapeSequence = section.getString("escape-sequence", null);
        if (escapeSequence != null && !escapeSequence.isEmpty()) {
            ret = ret.withEscapeSequence("");
        }
        return ret;
    }
}

