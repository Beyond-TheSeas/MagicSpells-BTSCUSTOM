/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons;

import com.nisovin.magicspells.shaded.org.apache.commons.FieldElement;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface Field<T> {
    public T getZero();

    public T getOne();

    public Class<? extends FieldElement<T>> getRuntimeClass();
}

