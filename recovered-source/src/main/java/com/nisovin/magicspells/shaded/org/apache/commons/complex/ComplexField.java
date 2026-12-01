/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.complex;

import com.nisovin.magicspells.shaded.org.apache.commons.Field;
import com.nisovin.magicspells.shaded.org.apache.commons.FieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.complex.Complex;
import java.io.Serializable;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class ComplexField
implements Field<Complex>,
Serializable {
    private static final long serialVersionUID = -6130362688700788798L;

    private ComplexField() {
    }

    public static ComplexField getInstance() {
        return LazyHolder.INSTANCE;
    }

    @Override
    public Complex getOne() {
        return Complex.ONE;
    }

    @Override
    public Complex getZero() {
        return Complex.ZERO;
    }

    @Override
    public Class<? extends FieldElement<Complex>> getRuntimeClass() {
        return Complex.class;
    }

    private Object readResolve() {
        return LazyHolder.INSTANCE;
    }

    private static class LazyHolder {
        private static final ComplexField INSTANCE = new ComplexField();

        private LazyHolder() {
        }
    }
}

