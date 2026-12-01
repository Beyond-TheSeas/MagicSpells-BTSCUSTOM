/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.moment;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.AbstractStorelessUnivariateStatistic;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.moment.SecondMoment;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.moment.Variance;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathUtils;
import java.io.Serializable;

public class StandardDeviation
extends AbstractStorelessUnivariateStatistic
implements Serializable {
    private static final long serialVersionUID = 5728716329662425188L;
    private Variance variance = null;

    public StandardDeviation() {
        this.variance = new Variance();
    }

    public StandardDeviation(SecondMoment m2) {
        this.variance = new Variance(m2);
    }

    public StandardDeviation(StandardDeviation original) throws NullArgumentException {
        StandardDeviation.copy(original, this);
    }

    public StandardDeviation(boolean isBiasCorrected) {
        this.variance = new Variance(isBiasCorrected);
    }

    public StandardDeviation(boolean isBiasCorrected, SecondMoment m2) {
        this.variance = new Variance(isBiasCorrected, m2);
    }

    public void increment(double d) {
        this.variance.increment(d);
    }

    public long getN() {
        return this.variance.getN();
    }

    public double getResult() {
        return FastMath.sqrt(this.variance.getResult());
    }

    public void clear() {
        this.variance.clear();
    }

    public double evaluate(double[] values2) throws MathIllegalArgumentException {
        return FastMath.sqrt(this.variance.evaluate(values2));
    }

    public double evaluate(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return FastMath.sqrt(this.variance.evaluate(values2, begin, length));
    }

    public double evaluate(double[] values2, double mean, int begin, int length) throws MathIllegalArgumentException {
        return FastMath.sqrt(this.variance.evaluate(values2, mean, begin, length));
    }

    public double evaluate(double[] values2, double mean) throws MathIllegalArgumentException {
        return FastMath.sqrt(this.variance.evaluate(values2, mean));
    }

    public boolean isBiasCorrected() {
        return this.variance.isBiasCorrected();
    }

    public void setBiasCorrected(boolean isBiasCorrected) {
        this.variance.setBiasCorrected(isBiasCorrected);
    }

    public StandardDeviation copy() {
        StandardDeviation result = new StandardDeviation();
        StandardDeviation.copy(this, result);
        return result;
    }

    public static void copy(StandardDeviation source, StandardDeviation dest) throws NullArgumentException {
        MathUtils.checkNotNull(source);
        MathUtils.checkNotNull(dest);
        dest.setData(source.getDataRef());
        dest.variance = source.variance.copy();
    }
}

