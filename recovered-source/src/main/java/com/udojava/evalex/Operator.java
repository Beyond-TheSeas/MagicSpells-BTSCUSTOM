/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.LazyOperator;
import java.math.BigDecimal;

public interface Operator
extends LazyOperator {
    public BigDecimal eval(BigDecimal var1, BigDecimal var2);
}

