/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.MessageFormatter;
import org.bukkit.ChatColor;

public class BukkitMessageFormatter
extends MessageFormatter<ChatColor> {
    public BukkitMessageFormatter(ChatColor ... colors) {
        super(colors);
    }

    @Override
    String format(ChatColor color, String message) {
        return color + message;
    }
}

