/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.LazyFunction;
import java.util.Locale;

public abstract class AbstractLazyFunction
implements LazyFunction {
    protected String name;
    protected int numParams;
    protected boolean booleanFunction;

    protected AbstractLazyFunction(String name, int numParams, boolean booleanFunction) {
        this.name = name.toUpperCase(Locale.ROOT);
        this.numParams = numParams;
        this.booleanFunction = booleanFunction;
    }

    protected AbstractLazyFunction(String name, int numParams) {
        this(name, numParams, false);
    }

    @Override
    public String getName() {
        return this.name;
    }

    @Override
    public int getNumParams() {
        return this.numParams;
    }

    @Override
    public boolean numParamsVaries() {
        return this.numParams < 0;
    }

    @Override
    public boolean isBooleanFunction() {
        return this.booleanFunction;
    }
}

