/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff;

import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface FieldButcherArrayProvider<T extends RealFieldElement<T>> {
    public T[] getC();

    public T[][] getA();

    public T[] getB();
}

