/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.AbstractOperator;
import com.udojava.evalex.Expression;
import java.math.BigDecimal;

public abstract class AbstractUnaryOperator
extends AbstractOperator {
    protected AbstractUnaryOperator(String oper, int precedence, boolean leftAssoc) {
        super(oper, precedence, leftAssoc);
    }

    @Override
    public Expression.LazyNumber eval(final Expression.LazyNumber v1, Expression.LazyNumber v2) {
        if (v2 != null) {
            throw new Expression.ExpressionException("Did not expect a second parameter for unary operator");
        }
        return new Expression.LazyNumber(){

            @Override
            public String getString() {
                return String.valueOf(AbstractUnaryOperator.this.evalUnary(v1.eval()));
            }

            @Override
            public BigDecimal eval() {
                return AbstractUnaryOperator.this.evalUnary(v1.eval());
            }
        };
    }

    @Override
    public BigDecimal eval(BigDecimal v1, BigDecimal v2) {
        if (v2 != null) {
            throw new Expression.ExpressionException("Did not expect a second parameter for unary operator");
        }
        return this.evalUnary(v1);
    }

    public abstract BigDecimal evalUnary(BigDecimal var1);
}

