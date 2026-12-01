/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.conversations.ConversationContext
 *  org.bukkit.conversations.ConversationPrefix
 */
package com.nisovin.magicspells.util;

import org.bukkit.conversations.ConversationContext;
import org.bukkit.conversations.ConversationPrefix;

public class MagicConversationPrefix
implements ConversationPrefix {
    private final String prefix;

    public MagicConversationPrefix(String prefix) {
        this.prefix = prefix;
    }

    public String getPrefix(ConversationContext paramConversationContext) {
        return this.prefix;
    }
}

