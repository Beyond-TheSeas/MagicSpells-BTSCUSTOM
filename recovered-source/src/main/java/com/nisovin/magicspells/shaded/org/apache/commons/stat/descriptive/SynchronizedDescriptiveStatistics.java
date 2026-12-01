/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.DescriptiveStatistics;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.UnivariateStatistic;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathUtils;

public class SynchronizedDescriptiveStatistics
extends DescriptiveStatistics {
    private static final long serialVersionUID = 1L;

    public SynchronizedDescriptiveStatistics() {
        this(-1);
    }

    public SynchronizedDescriptiveStatistics(int window) throws MathIllegalArgumentException {
        super(window);
    }

    public SynchronizedDescriptiveStatistics(SynchronizedDescriptiveStatistics original) throws NullArgumentException {
        SynchronizedDescriptiveStatistics.copy(original, this);
    }

    public synchronized void addValue(double v) {
        super.addValue(v);
    }

    public synchronized double apply(UnivariateStatistic stat) {
        return super.apply(stat);
    }

    public synchronized void clear() {
        super.clear();
    }

    public synchronized double getElement(int index) {
        return super.getElement(index);
    }

    public synchronized long getN() {
        return super.getN();
    }

    public synchronized double getStandardDeviation() {
        return super.getStandardDeviation();
    }

    public synchronized double getQuadraticMean() {
        return super.getQuadraticMean();
    }

    public synchronized double[] getValues() {
        return super.getValues();
    }

    public synchronized int getWindowSize() {
        return super.getWindowSize();
    }

    public synchronized void setWindowSize(int windowSize) throws MathIllegalArgumentException {
        super.setWindowSize(windowSize);
    }

    public synchronized String toString() {
        return super.toString();
    }

    public synchronized SynchronizedDescriptiveStatistics copy() {
        SynchronizedDescriptiveStatistics result = new SynchronizedDescriptiveStatistics();
        SynchronizedDescriptiveStatistics.copy(this, result);
        return result;
    }

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    public static void copy(SynchronizedDescriptiveStatistics source, SynchronizedDescriptiveStatistics dest) throws NullArgumentException {
        MathUtils.checkNotNull(source);
        MathUtils.checkNotNull(dest);
        SynchronizedDescriptiveStatistics synchronizedDescriptiveStatistics = source;
        synchronized (synchronizedDescriptiveStatistics) {
            SynchronizedDescriptiveStatistics synchronizedDescriptiveStatistics2 = dest;
            synchronized (synchronizedDescriptiveStatistics2) {
                DescriptiveStatistics.copy(source, dest);
            }
        }
    }
}

