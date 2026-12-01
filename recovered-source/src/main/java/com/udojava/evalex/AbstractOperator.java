/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.AbstractLazyOperator;
import com.udojava.evalex.Expression;
import com.udojava.evalex.Operator;
import java.math.BigDecimal;

public abstract class AbstractOperator
extends AbstractLazyOperator
implements Operator {
    protected AbstractOperator(String oper, int precedence, boolean leftAssoc, boolean booleanOperator, boolean unaryOperator) {
        super(oper, precedence, leftAssoc, booleanOperator, unaryOperator);
    }

    protected AbstractOperator(String oper, int precedence, boolean leftAssoc, boolean booleanOperator) {
        super(oper, precedence, leftAssoc, booleanOperator);
    }

    protected AbstractOperator(String oper, int precedence, boolean leftAssoc) {
        super(oper, precedence, leftAssoc);
    }

    @Override
    public Expression.LazyNumber eval(final Expression.LazyNumber v1, final Expression.LazyNumber v2) {
        if (v2 == null) {
            return new Expression.LazyNumber(){

                @Override
                public BigDecimal eval() {
                    return AbstractOperator.this.eval(v1.eval(), null);
                }

                @Override
                public String getString() {
                    return String.valueOf(AbstractOperator.this.eval(v1.eval(), null));
                }
            };
        }
        return new Expression.LazyNumber(){

            @Override
            public BigDecimal eval() {
                return AbstractOperator.this.eval(v1.eval(), v2.eval());
            }

            @Override
            public String getString() {
                return String.valueOf(AbstractOperator.this.eval(v1.eval(), v2.eval()));
            }
        };
    }
}

