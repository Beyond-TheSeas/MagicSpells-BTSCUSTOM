/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.ChatColor
 *  org.bukkit.entity.Player
 */
package catt.snoop.magicspell112.mana;

import catt.snoop.magicspell112.mana.ManaChangeEvent;
import catt.snoop.magicspell112.mana.ManaChangeReason;
import catt.snoop.magicspell112.mana.ManaRank;
import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.Util;
import com.nisovin.magicspells.util.compat.EventUtil;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class ManaBar {
    private String prefix;
    private final String playerName;
    private ManaRank rank;
    private ChatColor colorFull;
    private ChatColor colorEmpty;
    private int mana;
    private int maxMana;
    private int regenAmount;
    private boolean regenWithPercent;

    public ManaBar(Player player, ManaRank rank) {
        this.playerName = player.getName().toLowerCase();
        this.setRank(rank);
    }

    public void setRank(ManaRank rank) {
        this.rank = rank;
        this.mana = rank.getStartingMana();
        this.maxMana = rank.getMaxMana();
        this.regenAmount = rank.getRegenAmount();
        this.regenWithPercent = rank.isRegenWithPercent();
        this.setDisplayData(rank.getPrefix(), rank.getColorFull(), rank.getColorEmpty());
    }

    public Player getPlayer() {
        return PlayerNameUtils.getPlayerExact(this.playerName);
    }

    public ManaRank getManaRank() {
        return this.rank;
    }

    public int getMana() {
        return this.mana;
    }

    public int getMaxMana() {
        return this.maxMana;
    }

    public int getRegenAmount() {
        return this.regenAmount;
    }

    public void setMaxMana(int max) {
        this.maxMana = max;
        if (this.mana > this.maxMana) {
            this.mana = this.maxMana;
        }
    }

    public void setRegenAmount(int amount) {
        this.regenAmount = amount;
    }

    private void setDisplayData(String prefix, ChatColor colorFull, ChatColor colorEmpty) {
        this.prefix = Util.colorize(prefix);
        this.colorFull = colorFull;
        this.colorEmpty = colorEmpty;
    }

    public String getPrefix() {
        return this.prefix;
    }

    public ChatColor getColorFull() {
        return this.colorFull;
    }

    public ChatColor getColorEmpty() {
        return this.colorEmpty;
    }

    public boolean has(int amount) {
        return this.mana >= amount;
    }

    public boolean changeMana(int amount, ManaChangeReason reason) {
        int newAmt = this.mana;
        if (amount > 0) {
            if (this.mana == this.maxMana) {
                return false;
            }
            if ((newAmt += amount) > this.maxMana) {
                newAmt = this.maxMana;
            }
        } else if (amount < 0) {
            if (this.mana == 0) {
                return false;
            }
            if ((newAmt += amount) < 0) {
                newAmt = 0;
            }
        }
        if (newAmt == this.mana) {
            return false;
        }
        if ((newAmt = this.callManaChangeEvent(newAmt, reason)) > this.maxMana) {
            newAmt = this.maxMana;
        }
        if (newAmt < 0) {
            newAmt = 0;
        }
        if (newAmt == this.mana) {
            return false;
        }
        this.mana = newAmt;
        return true;
    }

    public boolean setMana(int amount, ManaChangeReason reason) {
        int newAmt = amount;
        if (newAmt > this.maxMana) {
            newAmt = this.maxMana;
        } else if (newAmt < 0) {
            newAmt = 0;
        }
        newAmt = this.callManaChangeEvent(newAmt, reason);
        if (newAmt == this.mana) {
            return false;
        }
        this.mana = newAmt;
        return true;
    }

    public boolean regenerate() {
        if (this.regenAmount > 0 && this.mana == this.maxMana || this.regenAmount < 0 && this.mana == 0) {
            return false;
        }
        int amountToRegen = this.regenAmount;
        if (this.regenWithPercent) {
            amountToRegen = this.maxMana * this.regenAmount / 100;
        }
        return this.changeMana(amountToRegen, ManaChangeReason.REGEN);
    }

    private int callManaChangeEvent(int newAmt, ManaChangeReason reason) {
        Player player = this.getPlayer();
        if (player == null || !player.isOnline()) {
            return newAmt;
        }
        ManaChangeEvent event = new ManaChangeEvent(player, this.mana, newAmt, this.maxMana, reason);
        EventUtil.call(event);
        return event.getNewAmount();
    }
}

