/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.sampling;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.sampling.StepInterpolator;

public interface StepHandler {
    public void init(double var1, double[] var3, double var4);

    public void handleStep(StepInterpolator var1, boolean var2) throws MaxCountExceededException;
}

