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

public class ManaCondition
extends OperatorCondition {
    private ManaHandler mana;
    private int amount;
    private boolean percent = true;

    @Override
    public boolean initialize(String var) {
        if (var.length() < 2) {
            return false;
        }
        super.initialize(var);
        String number = var.substring(1);
        this.mana = MagicSpells.getManaHandler();
        if (this.mana == null) {
            return false;
        }
        try {
            if (number.endsWith("%")) {
                this.percent = true;
                number = number.replace("%", "");
            }
            this.amount = Integer.parseInt(number);
            return true;
        }
        catch (NumberFormatException e) {
            DebugHandler.debugNumberFormat(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.mana(livingEntity);
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.mana(target);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }

    private boolean mana(LivingEntity livingEntity) {
        if (!(livingEntity instanceof Player)) {
            return false;
        }
        double currentMana = this.mana.getMana((Player)livingEntity);
        double percentMana = currentMana / (double)this.mana.getMaxMana((Player)livingEntity) * 100.0;
        if (this.equals) {
            if (this.percent) {
                return percentMana == (double)this.amount;
            }
            return currentMana == (double)this.amount;
        }
        if (this.moreThan) {
            if (this.percent) {
                return percentMana > (double)this.amount;
            }
            return currentMana > (double)this.amount;
        }
        if (this.lessThan) {
            if (this.percent) {
                return percentMana < (double)this.amount;
            }
            return currentMana < (double)this.amount;
        }
        return false;
    }
}

