/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.shaded.effectlib.math;

import com.nisovin.magicspells.shaded.effectlib.math.Transform;
import com.nisovin.magicspells.shaded.effectlib.math.Transforms;
import org.bukkit.configuration.ConfigurationSection;

public class dQuadraticTransform
implements Transform {
    private Transform a;
    private Transform b;
    private Transform c;

    @Override
    public void load(ConfigurationSection parameters) {
        this.a = Transforms.loadTransform(parameters, "a");
        this.b = Transforms.loadTransform(parameters, "b");
        this.c = Transforms.loadTransform(parameters, "c");
    }

    @Override
    public double get(double t) {
        return 2.0 * this.a.get(t) * (t + this.b.get(t)) + this.c.get(t);
    }
}

