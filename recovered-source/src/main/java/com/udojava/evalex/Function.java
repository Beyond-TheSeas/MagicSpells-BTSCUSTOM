/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.LazyFunction;
import java.math.BigDecimal;
import java.util.List;

public interface Function
extends LazyFunction {
    public BigDecimal eval(List<BigDecimal> var1);
}

