/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.MagicLocation;
import com.nisovin.magicspells.util.Util;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.entity.LivingEntity;

public class TestForBlockCondition
extends Condition {
    private MagicLocation location;
    private Material blockType;

    @Override
    public boolean initialize(String var) {
        try {
            String[] vars = var.split("=");
            String[] locs = vars[0].split(",");
            this.location = new MagicLocation(locs[0], Integer.parseInt(locs[1]), Integer.parseInt(locs[2]), Integer.parseInt(locs[3]));
            this.blockType = Util.getMaterial(vars[1]);
            return this.blockType != null && this.blockType.isBlock();
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        Location loc = this.location.getLocation();
        return loc != null && this.blockType.equals((Object)loc.getBlock().getType());
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.check(null);
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.check(null);
    }
}

