/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.Location
 *  org.bukkit.block.Block
 *  org.bukkit.block.Sign
 *  org.bukkit.entity.LivingEntity
 */
package com.nisovin.magicspells.castmodifiers.conditions;

import com.nisovin.magicspells.MagicSpells;
import com.nisovin.magicspells.castmodifiers.Condition;
import com.nisovin.magicspells.handlers.DebugHandler;
import com.nisovin.magicspells.util.MagicLocation;
import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Sign;
import org.bukkit.entity.LivingEntity;

public class SignTextCondition
extends Condition {
    private MagicLocation location;
    private String[] text;

    @Override
    public boolean initialize(String var) {
        try {
            String[] vars = var.split(",");
            this.location = new MagicLocation(vars[0], Integer.parseInt(vars[1]), Integer.parseInt(vars[2]), Integer.parseInt(vars[3]));
            String[] sign = vars[4].split("\\\\n");
            this.text = new String[sign.length];
            for (int i = 0; i < sign.length; ++i) {
                String replaced = sign[i].replaceAll("__", " ");
                this.text[i] = MagicSpells.getVolatileCodeHandler().colorize(replaced);
            }
            return true;
        }
        catch (Exception e) {
            DebugHandler.debugGeneral(e);
            return false;
        }
    }

    @Override
    public boolean check(LivingEntity livingEntity) {
        return this.checkSignText();
    }

    @Override
    public boolean check(LivingEntity livingEntity, LivingEntity target) {
        return this.checkSignText();
    }

    @Override
    public boolean check(LivingEntity livingEntity, Location location) {
        return this.checkSignText();
    }

    public boolean checkSignText() {
        Block block = this.location.getLocation().getBlock();
        if (!block.getType().name().contains("SIGN")) {
            return false;
        }
        Sign sign = (Sign)block.getState();
        for (int i = 0; i < sign.getLines().length; ++i) {
            if (this.text.length <= i || sign.getLine(i).contains(this.text[i])) continue;
            return false;
        }
        return true;
    }
}

