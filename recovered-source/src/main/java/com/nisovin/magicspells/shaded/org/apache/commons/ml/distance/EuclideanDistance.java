/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.distance;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.distance.DistanceMeasure;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathArrays;

public class EuclideanDistance
implements DistanceMeasure {
    private static final long serialVersionUID = 1717556319784040040L;

    public double compute(double[] a, double[] b) throws DimensionMismatchException {
        return MathArrays.distance(a, b);
    }
}

