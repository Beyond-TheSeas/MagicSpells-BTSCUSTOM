/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.entity.LivingEntity
 */
package catt.snoop.magicspell112.conditions;

import catt.snoop.magicspell112.worldguard.NoMagicZoneManager;
import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.Condition;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;

public class InNoMagicZoneCondition
extends Condition {
    private String zone;

    @Override
    public boolean initialize(String var) {
        if (var == null) {
            return false;
        }
        this.zone = var;
        return true;
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.check(livingEntity, livingEntity.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(target, target.getLocation());
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        NoMagicZoneManager man = MagicSpells.getNoMagicZoneManager();
        if (man == null) {
            return false;
        }
        return man.inZone(location, this.zone);
    }
}

