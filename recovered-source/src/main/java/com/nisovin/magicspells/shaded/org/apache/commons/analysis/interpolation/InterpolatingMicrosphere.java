/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.analysis.interpolation;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotPositiveException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotStrictlyPositiveException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.OutOfRangeException;
import com.nisovin.magicspells.shaded.org.apache.commons.random.UnitSphereRandomVectorGenerator;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathArrays;
import java.util.ArrayList;
import java.util.List;

public class InterpolatingMicrosphere {
    private final List<Facet> microsphere;
    private final List<FacetData> microsphereData;
    private final int dimension;
    private final int size;
    private final double maxDarkFraction;
    private final double darkThreshold;
    private final double background;

    protected InterpolatingMicrosphere(int dimension, int size, double maxDarkFraction, double darkThreshold, double background) {
        if (dimension <= 0) {
            throw new NotStrictlyPositiveException(dimension);
        }
        if (size <= 0) {
            throw new NotStrictlyPositiveException(size);
        }
        if (maxDarkFraction < 0.0 || maxDarkFraction > 1.0) {
            throw new OutOfRangeException(maxDarkFraction, (Number)0, 1);
        }
        if (darkThreshold < 0.0) {
            throw new NotPositiveException(darkThreshold);
        }
        this.dimension = dimension;
        this.size = size;
        this.maxDarkFraction = maxDarkFraction;
        this.darkThreshold = darkThreshold;
        this.background = background;
        this.microsphere = new ArrayList<Facet>(size);
        this.microsphereData = new ArrayList<FacetData>(size);
    }

    public InterpolatingMicrosphere(int dimension, int size, double maxDarkFraction, double darkThreshold, double background, UnitSphereRandomVectorGenerator rand) {
        this(dimension, size, maxDarkFraction, darkThreshold, background);
        for (int i = 0; i < size; ++i) {
            this.add(rand.nextVector(), false);
        }
    }

    protected InterpolatingMicrosphere(InterpolatingMicrosphere other) {
        this.dimension = other.dimension;
        this.size = other.size;
        this.maxDarkFraction = other.maxDarkFraction;
        this.darkThreshold = other.darkThreshold;
        this.background = other.background;
        this.microsphere = other.microsphere;
        this.microsphereData = new ArrayList<FacetData>(this.size);
        for (FacetData fd : other.microsphereData) {
            this.microsphereData.add(new FacetData(fd.illumination(), fd.sample()));
        }
    }

    public InterpolatingMicrosphere copy() {
        return new InterpolatingMicrosphere(this);
    }

    public int getDimension() {
        return this.dimension;
    }

    public int getSize() {
        return this.size;
    }

    public double value(double[] point, double[][] samplePoints, double[] sampleValues, double exponent, double noInterpolationTolerance) {
        if (exponent < 0.0) {
            throw new NotPositiveException(exponent);
        }
        this.clear();
        int numSamples = samplePoints.length;
        for (int i = 0; i < numSamples; ++i) {
            double[] diff = MathArrays.ebeSubtract(samplePoints[i], point);
            double diffNorm = MathArrays.safeNorm(diff);
            if (FastMath.abs(diffNorm) < noInterpolationTolerance) {
                return sampleValues[i];
            }
            double weight = FastMath.pow(diffNorm, -exponent);
            this.illuminate(diff, sampleValues[i], weight);
        }
        return this.interpolate();
    }

    protected void add(double[] normal, boolean copy) {
        if (this.microsphere.size() >= this.size) {
            throw new MaxCountExceededException(this.size);
        }
        if (normal.length > this.dimension) {
            throw new DimensionMismatchException(normal.length, this.dimension);
        }
        this.microsphere.add(new Facet(copy ? (double[])normal.clone() : normal));
        this.microsphereData.add(new FacetData(0.0, 0.0));
    }

    private double interpolate() {
        int darkCount = 0;
        double value = 0.0;
        double totalWeight = 0.0;
        for (FacetData fd : this.microsphereData) {
            double iV = fd.illumination();
            if (iV != 0.0) {
                value += iV * fd.sample();
                totalWeight += iV;
                continue;
            }
            ++darkCount;
        }
        double darkFraction = (double)darkCount / (double)this.size;
        return darkFraction <= this.maxDarkFraction ? value / totalWeight : this.background;
    }

    private void illuminate(double[] sampleDirection, double sampleValue, double weight) {
        for (int i = 0; i < this.size; ++i) {
            double illumination;
            double[] n = this.microsphere.get(i).getNormal();
            double cos = MathArrays.cosAngle(n, sampleDirection);
            if (!(cos > 0.0) || !((illumination = cos * weight) > this.darkThreshold) || !(illumination > this.microsphereData.get(i).illumination())) continue;
            this.microsphereData.set(i, new FacetData(illumination, sampleValue));
        }
    }

    private void clear() {
        for (int i = 0; i < this.size; ++i) {
            this.microsphereData.set(i, new FacetData(0.0, 0.0));
        }
    }

    private static class FacetData {
        private final double illumination;
        private final double sample;

        FacetData(double illumination, double sample) {
            this.illumination = illumination;
            this.sample = sample;
        }

        public double illumination() {
            return this.illumination;
        }

        public double sample() {
            return this.sample;
        }
    }

    private static class Facet {
        private final double[] normal;

        Facet(double[] n) {
            this.normal = n;
        }

        public double[] getNormal() {
            return this.normal;
        }
    }
}

