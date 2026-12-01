/*
 * Decompiled with CFR.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.ConfigurationSection
 */
package com.nisovin.magicspells.shaded.effectlib.math;

import com.nisovin.magicspells.shaded.effectlib.math.Transform;
import com.nisovin.magicspells.shaded.effectlib.math.Transforms;
import java.util.Collection;
import org.bukkit.configuration.ConfigurationSection;

public class MultiplyTransform
implements Transform {
    private Collection<Transform> inputs;

    @Override
    public void load(ConfigurationSection parameters) {
        this.inputs = Transforms.loadTransformList(parameters, "inputs");
    }

    @Override
    public double get(double t) {
        double value = 1.0;
        for (Transform transform : this.inputs) {
            value *= transform.get(t);
        }
        return value;
    }
}

