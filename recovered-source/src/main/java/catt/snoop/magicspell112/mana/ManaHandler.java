/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.entity.Player
 */
package catt.snoop.magicspell112.mana;

import catt.snoop.magicspell112.mana.ManaChangeReason;
import com.nisovin.magicspells.castmodifiers.ModifierSet;
import org.bukkit.entity.Player;

public abstract class ManaHandler {
    public abstract void initialize();

    public abstract void createManaBar(Player var1);

    public abstract boolean updateManaRankIfNecessary(Player var1);

    public abstract int getMaxMana(Player var1);

    public abstract void setMaxMana(Player var1, int var2);

    public abstract int getRegenAmount(Player var1);

    public abstract void setRegenAmount(Player var1, int var2);

    public abstract int getMana(Player var1);

    public abstract boolean hasMana(Player var1, int var2);

    public abstract boolean removeMana(Player var1, int var2, ManaChangeReason var3);

    public abstract boolean addMana(Player var1, int var2, ManaChangeReason var3);

    public abstract boolean setMana(Player var1, int var2, ManaChangeReason var3);

    public void showMana(Player player) {
        this.showMana(player, false);
    }

    public abstract void showMana(Player var1, boolean var2);

    public ModifierSet getModifiers() {
        return null;
    }

    public abstract void turnOff();
}

