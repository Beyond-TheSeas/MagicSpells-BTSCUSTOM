/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.AbstractLazyFunction;
import com.udojava.evalex.Expression;
import com.udojava.evalex.Function;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractFunction
extends AbstractLazyFunction
implements Function {
    protected AbstractFunction(String name, int numParams) {
        super(name, numParams);
    }

    protected AbstractFunction(String name, int numParams, boolean booleanFunction) {
        super(name, numParams, booleanFunction);
    }

    @Override
    public Expression.LazyNumber lazyEval(final List<Expression.LazyNumber> lazyParams) {
        return new Expression.LazyNumber(){
            private List<BigDecimal> params;

            @Override
            public BigDecimal eval() {
                return AbstractFunction.this.eval(this.getParams());
            }

            @Override
            public String getString() {
                return String.valueOf(AbstractFunction.this.eval(this.getParams()));
            }

            private List<BigDecimal> getParams() {
                if (this.params == null) {
                    this.params = new ArrayList<BigDecimal>();
                    for (Expression.LazyNumber lazyParam : lazyParams) {
                        this.params.add(lazyParam.eval());
                    }
                }
                return this.params;
            }
        };
    }
}

