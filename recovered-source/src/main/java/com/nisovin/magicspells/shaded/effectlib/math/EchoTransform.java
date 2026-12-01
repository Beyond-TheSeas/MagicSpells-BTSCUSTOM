/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.shaded.effectlib.math;

import com.nisovin.magicspells.shaded.effectlib.math.Transform;
import org.bukkit.configuration.ConfigurationSection;

public class EchoTransform
implements Transform {
    @Override
    public void load(ConfigurationSection parameters) {
    }

    @Override
    public double get(double t) {
        return t;
    }
}

