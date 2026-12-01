/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.function;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.BivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class Atan2
implements BivariateFunction {
    public double value(double x, double y) {
        return FastMath.atan2(x, y);
    }
}

