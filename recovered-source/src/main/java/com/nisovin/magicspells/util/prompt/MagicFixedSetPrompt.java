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

import com.nisovin.magicspells.util.prompt.MagicPromptResponder;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.FixedSetPrompt;
import org.bukkit.conversations.Prompt;

public class MagicFixedSetPrompt
extends FixedSetPrompt {
    private String promptText;
    private MagicPromptResponder responder;

    public MagicFixedSetPrompt(List<String> options) {
        super(new String[0]);
        this.fixedSet = new ArrayList<String>(options);
    }

    public MagicFixedSetPrompt(String ... options) {
        super(options);
    }

    public String getPromptText(ConversationContext context) {
        return this.promptText;
    }

    protected Prompt acceptValidatedInput(ConversationContext context, String input) {
        return this.responder.acceptValidatedInput(context, input);
    }

    public static MagicFixedSetPrompt fromConfigSection(ConfigurationSection section) {
        String promptText;
        List options = section.getStringList("options");
        if (options == null || options.isEmpty()) {
            return null;
        }
        MagicFixedSetPrompt ret = new MagicFixedSetPrompt(options);
        ret.responder = new MagicPromptResponder(section);
        ret.promptText = promptText = section.getString("prompt-text", "");
        return ret;
    }
}

