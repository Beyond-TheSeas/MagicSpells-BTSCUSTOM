/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface FieldSecondaryEquations<T extends RealFieldElement<T>> {
    public int getDimension();

    public void init(T var1, T[] var2, T[] var3, T var4);

    public T[] computeDerivatives(T var1, T[] var2, T[] var3, T[] var4) throws MaxCountExceededException, DimensionMismatchException;
}

