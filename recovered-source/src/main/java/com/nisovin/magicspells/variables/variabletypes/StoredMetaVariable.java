/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.attribute.Attribute
 *  org.bukkit.entity.Player
 */
package com.nisovin.magicspells.variables.variabletypes;

import com.nisovin.magicspells.util.PlayerNameUtils;
import com.nisovin.magicspells.util.compat.CompatBasics;
import com.nisovin.magicspells.variables.variabletypes.PlayerVariable;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Player;

public class StoredMetaVariable
extends PlayerVariable {
    private final String attributeName;
    private boolean safeHere = false;
    private boolean safetyChecked = false;
    private Attribute targetAttribute = null;

    public StoredMetaVariable(String attributeName) {
        this.permanent = true;
        this.attributeName = attributeName;
    }

    @Override
    public double getValue(String player) {
        if (!this.safetyChecked) {
            this.safeHere = this.calculateIsSafeHere();
            this.safetyChecked = true;
        }
        if (!this.safeHere) {
            return 0.0;
        }
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p == null) {
            return 0.0;
        }
        return p.getAttribute(this.targetAttribute).getBaseValue();
    }

    @Override
    public void set(String player, double amount) {
        if (!this.safetyChecked) {
            this.safeHere = this.calculateIsSafeHere();
            this.safetyChecked = true;
        }
        if (!this.safeHere) {
            return;
        }
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p == null) {
            return;
        }
        p.getAttribute(this.targetAttribute).setBaseValue(amount);
    }

    private boolean calculateIsSafeHere() {
        boolean safe = CompatBasics.runsWithoutError(() -> {
            this.targetAttribute = Attribute.valueOf((String)this.attributeName);
        });
        return safe && this.targetAttribute != null;
    }

    @Override
    public void reset(String player) {
        if (!this.safetyChecked) {
            this.safeHere = this.calculateIsSafeHere();
            this.safetyChecked = true;
        }
        if (!this.safeHere) {
            return;
        }
        Player p = PlayerNameUtils.getPlayerExact(player);
        if (p == null) {
            return;
        }
        p.getAttribute(this.targetAttribute).setBaseValue(p.getAttribute(this.targetAttribute).getDefaultValue());
    }
}

