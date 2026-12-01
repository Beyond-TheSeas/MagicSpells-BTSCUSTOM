/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.sofm.util;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotStrictlyPositiveException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooLargeException;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class ExponentialDecayFunction {
    private final double a;
    private final double oneOverB;

    public ExponentialDecayFunction(double initValue, double valueAtNumCall, long numCall) {
        if (initValue <= 0.0) {
            throw new NotStrictlyPositiveException(initValue);
        }
        if (valueAtNumCall <= 0.0) {
            throw new NotStrictlyPositiveException(valueAtNumCall);
        }
        if (valueAtNumCall >= initValue) {
            throw new NumberIsTooLargeException(valueAtNumCall, (Number)initValue, false);
        }
        if (numCall <= 0L) {
            throw new NotStrictlyPositiveException(numCall);
        }
        this.a = initValue;
        this.oneOverB = -FastMath.log(valueAtNumCall / initValue) / (double)numCall;
    }

    public double value(long numCall) {
        return this.a * FastMath.exp((double)(-numCall) * this.oneOverB);
    }
}

