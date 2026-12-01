/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 *  org.bukkit.entity.Player
 */
package catt.snoop.magicspell112.mana;

import catt.snoop.magicspell112.conditions.util.OperatorCondition;
import catt.snoop.magicspell112.mana.ManaHandler;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.handlers.DebugHandler;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;

public class MaxManaCondition
extends OperatorCondition {
    private ManaHandler mana;
    private int amount = 0;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        this.mana = MagicSpells.getManaHandler();
        if (this.mana == null) {
            return false;
        }
        try {
            this.amount = Integer.parseInt(var.substring(1));
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.maxMana(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.maxMana(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean maxMana(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        if (this.equals) {
            return this.mana.getMaxMana((Player)livingEntity) == this.amount;
        }
        if (this.moreThan) {
            return this.mana.getMaxMana((Player)livingEntity) > this.amount;
        }
        if (this.lessThan) {
            return this.mana.getMaxMana((Player)livingEntity) < this.amount;
        }
        return false;
    }
}

