/*
 * Decompiled with CFR.
 */
package com.udojava.evalex;

import com.udojava.evalex.LazyOperator;

public abstract class AbstractLazyOperator
implements LazyOperator {
    protected String oper;
    protected int precedence;
    protected boolean leftAssoc;
    protected boolean booleanOperator = false;
    protected boolean unaryOperator;

    protected AbstractLazyOperator(String oper, int precedence, boolean leftAssoc, boolean booleanOperator, boolean unaryOperator) {
        this.oper = oper;
        this.precedence = precedence;
        this.leftAssoc = leftAssoc;
        this.booleanOperator = booleanOperator;
        this.unaryOperator = unaryOperator;
    }

    protected AbstractLazyOperator(String oper, int precedence, boolean leftAssoc, boolean booleanOperator) {
        this.oper = oper;
        this.precedence = precedence;
        this.leftAssoc = leftAssoc;
        this.booleanOperator = booleanOperator;
        this.unaryOperator = false;
    }

    protected AbstractLazyOperator(String oper, int precedence, boolean leftAssoc) {
        this.oper = oper;
        this.precedence = precedence;
        this.leftAssoc = leftAssoc;
        this.unaryOperator = false;
    }

    @Override
    public String getOper() {
        return this.oper;
    }

    @Override
    public int getPrecedence() {
        return this.precedence;
    }

    @Override
    public boolean isLeftAssoc() {
        return this.leftAssoc;
    }

    @Override
    public boolean isBooleanOperator() {
        return this.booleanOperator;
    }

    @Override
    public boolean isUnaryOperator() {
        return this.unaryOperator;
    }
}

