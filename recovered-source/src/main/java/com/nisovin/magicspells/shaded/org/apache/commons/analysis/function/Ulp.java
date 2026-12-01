/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.function;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class Ulp
implements UnivariateFunction {
    public double value(double x) {
        return FastMath.ulp(x);
    }
}

