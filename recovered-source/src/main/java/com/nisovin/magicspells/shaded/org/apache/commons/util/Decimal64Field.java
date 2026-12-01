/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.util;

import com.nisovin.magicspells.shaded.org.apache.commons.Field;
import com.nisovin.magicspells.shaded.org.apache.commons.FieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.util.Decimal64;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class Decimal64Field
implements Field<Decimal64> {
    private static final Decimal64Field INSTANCE = new Decimal64Field();

    private Decimal64Field() {
    }

    public static final Decimal64Field getInstance() {
        return INSTANCE;
    }

    @Override
    public Decimal64 getZero() {
        return Decimal64.ZERO;
    }

    @Override
    public Decimal64 getOne() {
        return Decimal64.ONE;
    }

    @Override
    public Class<? extends FieldElement<Decimal64>> getRuntimeClass() {
        return Decimal64.class;
    }
}

