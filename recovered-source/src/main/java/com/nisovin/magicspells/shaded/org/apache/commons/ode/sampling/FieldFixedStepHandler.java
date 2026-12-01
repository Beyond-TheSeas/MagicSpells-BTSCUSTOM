/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.sampling;

import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldODEStateAndDerivative;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface FieldFixedStepHandler<T extends RealFieldElement<T>> {
    public void init(FieldODEStateAndDerivative<T> var1, T var2);

    public void handleStep(FieldODEStateAndDerivative<T> var1, boolean var2);
}

