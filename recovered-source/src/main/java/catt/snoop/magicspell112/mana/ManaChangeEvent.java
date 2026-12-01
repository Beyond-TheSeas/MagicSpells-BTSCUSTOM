/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Event
 *  org.bukkit.event.HandlerList
 */
package catt.snoop.magicspell112.mana;

import catt.snoop.magicspell112.mana.ManaChangeReason;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ManaChangeEvent
extends Event {
    private static final HandlerList handlers = new HandlerList();
    private final Player player;
    private final int oldAmt;
    private int newAmt;
    private final int maxMana;
    private final ManaChangeReason reason;

    public ManaChangeEvent(Player player, int oldAmt, int newAmt, int maxMana, ManaChangeReason reason) {
        this.player = player;
        this.oldAmt = oldAmt;
        this.newAmt = newAmt;
        this.maxMana = maxMana;
        this.reason = reason;
    }

    public Player getPlayer() {
        return this.player;
    }

    public int getOldAmount() {
        return this.oldAmt;
    }

    public int getNewAmount() {
        return this.newAmt;
    }

    public void setNewAmount(int mana) {
        this.newAmt = mana;
    }

    public int getMaxMana() {
        return this.maxMana;
    }

    public ManaChangeReason getReason() {
        return this.reason;
    }

    public HandlerList getHandlers() {
        return handlers;
    }

    public static HandlerList getHandlerList() {
        return handlers;
    }
}

