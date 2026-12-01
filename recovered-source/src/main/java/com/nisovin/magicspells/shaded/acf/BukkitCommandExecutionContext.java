/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.shaded.acf;

import com.nisovin.magicspells.shaded.acf.BukkitCommandIssuer;
import com.nisovin.magicspells.shaded.acf.CommandExecutionContext;
import com.nisovin.magicspells.shaded.acf.CommandParameter;
import com.nisovin.magicspells.shaded.acf.RegisteredCommand;
import java.util.List;
import java.util.Map;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class BukkitCommandExecutionContext
extends CommandExecutionContext<BukkitCommandExecutionContext, BukkitCommandIssuer> {
    BukkitCommandExecutionContext(RegisteredCommand cmd, CommandParameter param, BukkitCommandIssuer sender, List<String> args2, int index, Map<String, Object> passedArgs) {
        super(cmd, param, sender, args2, index, passedArgs);
    }

    public CommandSender getSender() {
        return ((BukkitCommandIssuer)this.issuer).getIssuer();
    }

    public Player getPlayer() {
        return ((BukkitCommandIssuer)this.issuer).getPlayer();
    }
}

