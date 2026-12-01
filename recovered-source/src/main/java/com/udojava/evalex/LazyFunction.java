/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.Expression;
import java.util.List;

public interface LazyFunction {
    public String getName();

    public int getNumParams();

    public boolean numParamsVaries();

    public boolean isBooleanFunction();

    public Expression.LazyNumber lazyEval(List<Expression.LazyNumber> var1);
}

