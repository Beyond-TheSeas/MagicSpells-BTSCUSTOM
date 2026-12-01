/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NoDataException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotPositiveException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooSmallException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.Localizable;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.util.LocalizedFormats;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.Frequency;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.DescriptiveStatistics;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.UnivariateStatistic;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.moment.GeometricMean;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.moment.Mean;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.moment.Variance;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.rank.Max;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.rank.Min;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.rank.Percentile;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.summary.Product;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.summary.Sum;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.summary.SumOfLogs;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.summary.SumOfSquares;
import java.util.List;

public final class StatUtils {
    private static final UnivariateStatistic SUM = new Sum();
    private static final UnivariateStatistic SUM_OF_SQUARES = new SumOfSquares();
    private static final UnivariateStatistic PRODUCT = new Product();
    private static final UnivariateStatistic SUM_OF_LOGS = new SumOfLogs();
    private static final UnivariateStatistic MIN = new Min();
    private static final UnivariateStatistic MAX = new Max();
    private static final UnivariateStatistic MEAN = new Mean();
    private static final Variance VARIANCE = new Variance();
    private static final Percentile PERCENTILE = new Percentile();
    private static final GeometricMean GEOMETRIC_MEAN = new GeometricMean();

    private StatUtils() {
    }

    public static double sum(double[] values2) throws MathIllegalArgumentException {
        return SUM.evaluate(values2);
    }

    public static double sum(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return SUM.evaluate(values2, begin, length);
    }

    public static double sumSq(double[] values2) throws MathIllegalArgumentException {
        return SUM_OF_SQUARES.evaluate(values2);
    }

    public static double sumSq(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return SUM_OF_SQUARES.evaluate(values2, begin, length);
    }

    public static double product(double[] values2) throws MathIllegalArgumentException {
        return PRODUCT.evaluate(values2);
    }

    public static double product(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return PRODUCT.evaluate(values2, begin, length);
    }

    public static double sumLog(double[] values2) throws MathIllegalArgumentException {
        return SUM_OF_LOGS.evaluate(values2);
    }

    public static double sumLog(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return SUM_OF_LOGS.evaluate(values2, begin, length);
    }

    public static double mean(double[] values2) throws MathIllegalArgumentException {
        return MEAN.evaluate(values2);
    }

    public static double mean(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return MEAN.evaluate(values2, begin, length);
    }

    public static double geometricMean(double[] values2) throws MathIllegalArgumentException {
        return GEOMETRIC_MEAN.evaluate(values2);
    }

    public static double geometricMean(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return GEOMETRIC_MEAN.evaluate(values2, begin, length);
    }

    public static double variance(double[] values2) throws MathIllegalArgumentException {
        return VARIANCE.evaluate(values2);
    }

    public static double variance(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return VARIANCE.evaluate(values2, begin, length);
    }

    public static double variance(double[] values2, double mean, int begin, int length) throws MathIllegalArgumentException {
        return VARIANCE.evaluate(values2, mean, begin, length);
    }

    public static double variance(double[] values2, double mean) throws MathIllegalArgumentException {
        return VARIANCE.evaluate(values2, mean);
    }

    public static double populationVariance(double[] values2) throws MathIllegalArgumentException {
        return new Variance(false).evaluate(values2);
    }

    public static double populationVariance(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return new Variance(false).evaluate(values2, begin, length);
    }

    public static double populationVariance(double[] values2, double mean, int begin, int length) throws MathIllegalArgumentException {
        return new Variance(false).evaluate(values2, mean, begin, length);
    }

    public static double populationVariance(double[] values2, double mean) throws MathIllegalArgumentException {
        return new Variance(false).evaluate(values2, mean);
    }

    public static double max(double[] values2) throws MathIllegalArgumentException {
        return MAX.evaluate(values2);
    }

    public static double max(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return MAX.evaluate(values2, begin, length);
    }

    public static double min(double[] values2) throws MathIllegalArgumentException {
        return MIN.evaluate(values2);
    }

    public static double min(double[] values2, int begin, int length) throws MathIllegalArgumentException {
        return MIN.evaluate(values2, begin, length);
    }

    public static double percentile(double[] values2, double p) throws MathIllegalArgumentException {
        return PERCENTILE.evaluate(values2, p);
    }

    public static double percentile(double[] values2, int begin, int length, double p) throws MathIllegalArgumentException {
        return PERCENTILE.evaluate(values2, begin, length, p);
    }

    public static double sumDifference(double[] sample1, double[] sample2) throws DimensionMismatchException, NoDataException {
        int n = sample1.length;
        if (n != sample2.length) {
            throw new DimensionMismatchException(n, sample2.length);
        }
        if (n <= 0) {
            throw new NoDataException(LocalizedFormats.INSUFFICIENT_DIMENSION);
        }
        double result = 0.0;
        for (int i = 0; i < n; ++i) {
            result += sample1[i] - sample2[i];
        }
        return result;
    }

    public static double meanDifference(double[] sample1, double[] sample2) throws DimensionMismatchException, NoDataException {
        return StatUtils.sumDifference(sample1, sample2) / (double)sample1.length;
    }

    public static double varianceDifference(double[] sample1, double[] sample2, double meanDifference) throws DimensionMismatchException, NumberIsTooSmallException {
        double sum1 = 0.0;
        double sum2 = 0.0;
        double diff = 0.0;
        int n = sample1.length;
        if (n != sample2.length) {
            throw new DimensionMismatchException(n, sample2.length);
        }
        if (n < 2) {
            throw new NumberIsTooSmallException(n, (Number)2, true);
        }
        for (int i = 0; i < n; ++i) {
            diff = sample1[i] - sample2[i];
            sum1 += (diff - meanDifference) * (diff - meanDifference);
            sum2 += diff - meanDifference;
        }
        return (sum1 - sum2 * sum2 / (double)n) / (double)(n - 1);
    }

    public static double[] normalize(double[] sample) {
        DescriptiveStatistics stats = new DescriptiveStatistics();
        for (int i = 0; i < sample.length; ++i) {
            stats.addValue(sample[i]);
        }
        double mean = stats.getMean();
        double standardDeviation = stats.getStandardDeviation();
        double[] standardizedSample = new double[sample.length];
        for (int i = 0; i < sample.length; ++i) {
            standardizedSample[i] = (sample[i] - mean) / standardDeviation;
        }
        return standardizedSample;
    }

    public static double[] mode(double[] sample) throws MathIllegalArgumentException {
        if (sample == null) {
            throw new NullArgumentException(LocalizedFormats.INPUT_ARRAY, new Object[0]);
        }
        return StatUtils.getMode(sample, 0, sample.length);
    }

    public static double[] mode(double[] sample, int begin, int length) {
        if (sample == null) {
            throw new NullArgumentException(LocalizedFormats.INPUT_ARRAY, new Object[0]);
        }
        if (begin < 0) {
            throw new NotPositiveException((Localizable)LocalizedFormats.START_POSITION, begin);
        }
        if (length < 0) {
            throw new NotPositiveException((Localizable)LocalizedFormats.LENGTH, length);
        }
        return StatUtils.getMode(sample, begin, length);
    }

    private static double[] getMode(double[] values2, int begin, int length) {
        Frequency freq = new Frequency();
        for (int i = begin; i < begin + length; ++i) {
            double value = values2[i];
            if (Double.isNaN(value)) continue;
            freq.addValue(Double.valueOf(value));
        }
        List<Comparable<?>> list = freq.getMode();
        double[] modes = new double[list.size()];
        int i = 0;
        for (Comparable<?> c : list) {
            modes[i++] = (Double)c;
        }
        return modes;
    }
}

