/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.distance;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import java.io.Serializable;

public interface DistanceMeasure
extends Serializable {
    public double compute(double[] var1, double[] var2) throws DimensionMismatchException;
}

