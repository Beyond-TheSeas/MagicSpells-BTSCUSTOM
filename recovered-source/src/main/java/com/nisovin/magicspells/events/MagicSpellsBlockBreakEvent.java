/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.block.Block
 *  org.bukkit.entity.Player
 *  org.bukkit.event.block.BlockBreakEvent
 */
package com.nisovin.magicspells.events;

import com.nisovin.magicspells.events.IMagicSpellsCompatEvent;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.block.BlockBreakEvent;

public class MagicSpellsBlockBreakEvent
extends BlockBreakEvent
implements IMagicSpellsCompatEvent {
    public MagicSpellsBlockBreakEvent(Block theBlock, Player player) {
        super(theBlock, player);
    }
}

