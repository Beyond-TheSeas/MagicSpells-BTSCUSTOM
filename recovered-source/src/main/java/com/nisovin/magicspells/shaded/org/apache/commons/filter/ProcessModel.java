/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.filter;

import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealMatrix;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealVector;

public interface ProcessModel {
    public RealMatrix getStateTransitionMatrix();

    public RealMatrix getControlMatrix();

    public RealMatrix getProcessNoise();

    public RealVector getInitialStateEstimate();

    public RealMatrix getInitialErrorCovariance();
}

