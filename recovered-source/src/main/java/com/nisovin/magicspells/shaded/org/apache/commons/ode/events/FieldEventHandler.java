/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.events;

import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldODEState;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldODEStateAndDerivative;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.events.Action;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface FieldEventHandler<T extends RealFieldElement<T>> {
    public void init(FieldODEStateAndDerivative<T> var1, T var2);

    public T g(FieldODEStateAndDerivative<T> var1);

    public Action eventOccurred(FieldODEStateAndDerivative<T> var1, boolean var2);

    public FieldODEState<T> resetState(FieldODEStateAndDerivative<T> var1);
}

