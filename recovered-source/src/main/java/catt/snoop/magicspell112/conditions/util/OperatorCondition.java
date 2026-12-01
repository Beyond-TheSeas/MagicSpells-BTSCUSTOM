/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package catt.snoop.magicspell112.conditions.util;

import com.nisovin.magicspells.castmodifiers.Condition;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class OperatorCondition
extends Condition {
    public boolean equals;
    public boolean moreThan;
    public boolean lessThan;

    @Override
    public boolean initialize(String var) {
        switch (var.charAt(0)) {
            case ':': 
            case '=': {
                this.equals = true;
                break;
            }
            case '>': {
                this.moreThan = true;
                break;
            }
            case '<': {
                this.lessThan = true;
                break;
            }
            default: {
                return false;
            }
        }
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return false;
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return false;
    }
}

