/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.conversations.ConversationContext
 *  org.bukkit.conversations.Prompt
 *  org.bukkit.conversations.RegexPrompt
 */
package com.nisovin.magicspells.util.prompt;

import com.nisovin.magicspells.util.prompt.MagicPromptResponder;
import java.util.regex.Pattern;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.conversations.RegexPrompt;

public class MagicRegexPrompt
extends RegexPrompt {
    private String promptText;
    private MagicPromptResponder responder;

    public MagicRegexPrompt(String pattern) {
        super(pattern);
    }

    public MagicRegexPrompt(Pattern pattern) {
        super(pattern);
    }

    public String getPromptText(ConversationContext paramConversationContext) {
        return this.promptText;
    }

    protected Prompt acceptValidatedInput(ConversationContext paramConversationContext, String paramString) {
        return this.responder.acceptValidatedInput(paramConversationContext, paramString);
    }

    public static MagicRegexPrompt fromConfigSection(ConfigurationSection section) {
        String promptText;
        String regexp = section.getString("regexp", null);
        if (regexp == null || regexp.isEmpty()) {
            return null;
        }
        MagicRegexPrompt ret = new MagicRegexPrompt(regexp);
        ret.responder = new MagicPromptResponder(section);
        ret.promptText = promptText = section.getString("prompt-text", "");
        return ret;
    }
}

