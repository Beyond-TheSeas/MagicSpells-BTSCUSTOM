/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.neuralnet.sofm.util;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.function.Logistic;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotStrictlyPositiveException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooLargeException;

public class QuasiSigmoidDecayFunction {
    private final Logistic sigmoid;
    private final double scale;

    public QuasiSigmoidDecayFunction(double initValue, double slope, long numCall) {
        if (initValue <= 0.0) {
            throw new NotStrictlyPositiveException(initValue);
        }
        if (slope >= 0.0) {
            throw new NumberIsTooLargeException(slope, (Number)0, false);
        }
        if (numCall <= 1L) {
            throw new NotStrictlyPositiveException(numCall);
        }
        double k = initValue;
        double m = numCall;
        double b = 4.0 * slope / initValue;
        double q = 1.0;
        double a = 0.0;
        double n = 1.0;
        this.sigmoid = new Logistic(k, m, b, 1.0, 0.0, 1.0);
        double y0 = this.sigmoid.value(0.0);
        this.scale = k / y0;
    }

    public double value(long numCall) {
        return this.scale * this.sigmoid.value(numCall);
    }
}

