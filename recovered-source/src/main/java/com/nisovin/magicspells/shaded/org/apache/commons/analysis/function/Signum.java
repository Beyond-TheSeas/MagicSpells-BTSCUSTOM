/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.function;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class Signum
implements UnivariateFunction {
    public double value(double x) {
        return FastMath.signum(x);
    }
}

