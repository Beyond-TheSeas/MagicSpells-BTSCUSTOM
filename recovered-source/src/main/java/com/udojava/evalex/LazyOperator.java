/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.Expression;

public interface LazyOperator {
    public String getOper();

    public int getPrecedence();

    public boolean isLeftAssoc();

    public boolean isBooleanOperator();

    public boolean isUnaryOperator();

    public Expression.LazyNumber eval(Expression.LazyNumber var1, Expression.LazyNumber var2);
}

