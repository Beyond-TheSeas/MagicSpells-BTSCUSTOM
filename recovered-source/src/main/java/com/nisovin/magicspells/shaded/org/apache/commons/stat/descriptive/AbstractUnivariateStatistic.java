/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotPositiveException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooLargeException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.UnivariateStatistic;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathArrays;

public abstract class AbstractUnivariateStatistic
implements UnivariateStatistic {
    private double[] storedData;

    public void setData(double[] values2) {
        this.storedData = values2 == null ? null : (double[])values2.clone();
    }

    public double[] getData() {
        return this.storedData == null ? null : (double[])this.storedData.clone();
    }

    protected double[] getDataRef() {
        return this.storedData;
    }

    public void setData(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        if (values2 == null) {
            throw new NullArgumentException(LocalizedFormats.INPUT_ARRAY, new Object[0]);
        }
        if (begin < 0) {
            throw new NotPositiveException((Localizable)LocalizedFormats.START_POSITION, begin);
        }
        if (length < 0) {
            throw new NotPositiveException((Localizable)LocalizedFormats.LENGTH, length);
        }
        if (begin + length > values2.length) {
            throw new NumberIsTooLargeException((Localizable)LocalizedFormats.SUBARRAY_ENDS_AFTER_ARRAY_END, (Number)(begin + length), values2.length, true);
        }
        this.storedData = new double[length];
        System.arraycopy(values2, begin, this.storedData, 0, length);
    }

    public double evaluate() throws MathIllegalArgumentException {
        return this.evaluate(this.storedData);
    }

    public double evaluate(double[] values2) throws MathIllegalArgumentException {
        this.test(values2, 0, 0);
        return this.evaluate(values2, 0, values2.length);
    }

    public abstract double evaluate(double[] var1, int var2, int var3) throws MathIllegalArgumentException;

    public abstract UnivariateStatistic copy();

    protected boolean test(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return MathArrays.verifyValues(values2, begin, length, false);
    }

    protected boolean test(double[] values2, int begin, int length, boolean allowEmpty) throws MathIllegalArgumentException {
        return MathArrays.verifyValues(values2, begin, length, allowEmpty);
    }

    protected boolean test(double[] values2, double[] weights, int begin, int length) throws MathIllegalArgumentException {
        return MathArrays.verifyValues(values2, weights, begin, length, false);
    }

    protected boolean test(double[] values2, double[] weights, int begin, int length, boolean allowEmpty) throws MathIllegalArgumentException {
        return MathArrays.verifyValues(values2, weights, begin, length, allowEmpty);
    }
}

