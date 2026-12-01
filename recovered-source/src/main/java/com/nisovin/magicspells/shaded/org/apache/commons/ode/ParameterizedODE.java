/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.ode.Parameterizable;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.UnknownParameterException;

public interface ParameterizedODE
extends Parameterizable {
    public double getParameter(String var1) throws UnknownParameterException;

    public void setParameter(String var1, double var2) throws UnknownParameterException;
}

