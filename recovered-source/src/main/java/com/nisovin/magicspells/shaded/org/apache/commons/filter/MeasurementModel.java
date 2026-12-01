/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.filter;

import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealMatrix;

public interface MeasurementModel {
    public RealMatrix getMeasurementMatrix();

    public RealMatrix getMeasurementNoise();
}

