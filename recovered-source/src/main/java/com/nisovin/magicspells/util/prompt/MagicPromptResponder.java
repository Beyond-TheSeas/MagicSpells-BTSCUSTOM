/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.conversations.Conversable
 *  org.bukkit.conversations.ConversationContext
 *  org.bukkit.conversations.Prompt
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.util.prompt;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.util.prompt.ConversationContextUtil;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.conversations.Conversable;
import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.Prompt;
import org.bukkit.entity.Player;

public class MagicPromptResponder {
    boolean saveToVariable;
    String variableName;

    public MagicPromptResponder(ConfigurationSection section) {
        this.variableName = section.getString("variable-name", null);
        this.saveToVariable = MagicSpells.getVariableManager().getVariable(this.variableName) != null;
    }

    public Prompt acceptValidatedInput(ConversationContext paramConversationContext, String paramString) {
        String playerName = null;
        Conversable who = ConversationContextUtil.getConversable(paramConversationContext.getAllSessionData());
        if (who instanceof Player) {
            playerName = ((Player)who).getName();
        }
        if (this.saveToVariable) {
            MagicSpells.getVariableManager().set(this.variableName, playerName, paramString);
        }
        return Prompt.END_OF_CONVERSATION;
    }
}

