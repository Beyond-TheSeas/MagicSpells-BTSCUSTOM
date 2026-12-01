/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.UnivariateSolver;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.events.EventHandler;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.sampling.StepHandler;
import java.util.Collection;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface ODEIntegrator {
    public String getName();

    public void addStepHandler(StepHandler var1);

    public Collection<StepHandler> getStepHandlers();

    public void clearStepHandlers();

    public void addEventHandler(EventHandler var1, double var2, double var4, int var6);

    public void addEventHandler(EventHandler var1, double var2, double var4, int var6, UnivariateSolver var7);

    public Collection<EventHandler> getEventHandlers();

    public void clearEventHandlers();

    public double getCurrentStepStart();

    public double getCurrentSignedStepsize();

    public void setMaxEvaluations(int var1);

    public int getMaxEvaluations();

    public int getEvaluations();
}

