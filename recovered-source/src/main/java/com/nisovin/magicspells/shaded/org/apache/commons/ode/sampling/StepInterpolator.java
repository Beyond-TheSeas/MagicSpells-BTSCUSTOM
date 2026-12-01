/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.sampling;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import java.io.Externalizable;

public interface StepInterpolator
extends Externalizable {
    public double getPreviousTime();

    public double getCurrentTime();

    public double getInterpolatedTime();

    public void setInterpolatedTime(double var1);

    public double[] getInterpolatedState() throws MaxCountExceededException;

    public double[] getInterpolatedDerivatives() throws MaxCountExceededException;

    public double[] getInterpolatedSecondaryState(int var1) throws MaxCountExceededException;

    public double[] getInterpolatedSecondaryDerivatives(int var1) throws MaxCountExceededException;

    public boolean isForward();

    public StepInterpolator copy() throws MaxCountExceededException;
}

