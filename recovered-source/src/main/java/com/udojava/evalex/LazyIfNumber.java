/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.Expression;
import java.math.BigDecimal;
import java.util.List;

public class LazyIfNumber
implements Expression.LazyNumber {
    private List<Expression.LazyNumber> lazyParams;

    public LazyIfNumber(List<Expression.LazyNumber> lazyParams) {
        this.lazyParams = lazyParams;
    }

    @Override
    public BigDecimal eval() {
        BigDecimal result = this.lazyParams.get(0).eval();
        this.assertNotNull(result);
        boolean isTrue = result.compareTo(BigDecimal.ZERO) != 0;
        return isTrue ? this.lazyParams.get(1).eval() : this.lazyParams.get(2).eval();
    }

    @Override
    public String getString() {
        return this.lazyParams.get(0).getString();
    }

    private void assertNotNull(BigDecimal v1) {
        if (v1 == null) {
            throw new ArithmeticException("Operand may not be null");
        }
    }
}

