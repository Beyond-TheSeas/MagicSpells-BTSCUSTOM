/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.sampling;

import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldODEStateAndDerivative;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface FieldStepInterpolator<T extends RealFieldElement<T>> {
    public FieldODEStateAndDerivative<T> getPreviousState();

    public FieldODEStateAndDerivative<T> getCurrentState();

    public FieldODEStateAndDerivative<T> getInterpolatedState(T var1);

    public boolean isForward();
}

