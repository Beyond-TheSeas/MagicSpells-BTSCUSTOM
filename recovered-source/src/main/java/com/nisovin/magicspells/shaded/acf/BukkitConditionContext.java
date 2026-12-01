/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.BukkitCommandIssuer;
import com.nisovin.magicspells.shaded.acf.ConditionContext;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BukkitConditionContext
extends ConditionContext<BukkitCommandIssuer> {
    BukkitConditionContext(BukkitCommandIssuer issuer, String config) {
        super(issuer, config);
    }

    public CommandSender getSender() {
        return ((BukkitCommandIssuer)this.getIssuer()).getIssuer();
    }

    public Player getPlayer() {
        return ((BukkitCommandIssuer)this.getIssuer()).getPlayer();
    }
}

