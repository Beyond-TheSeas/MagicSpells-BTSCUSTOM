/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.BracketedRealFieldUnivariateSolver;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NoBracketingException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooSmallException;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldExpandableODE;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldODEState;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldODEStateAndDerivative;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.events.FieldEventHandler;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.sampling.FieldStepHandler;
import java.util.Collection;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public interface FirstOrderFieldIntegrator<T extends RealFieldElement<T>> {
    public String getName();

    public void addStepHandler(FieldStepHandler<T> var1);

    public Collection<FieldStepHandler<T>> getStepHandlers();

    public void clearStepHandlers();

    public void addEventHandler(FieldEventHandler<T> var1, double var2, double var4, int var6);

    public void addEventHandler(FieldEventHandler<T> var1, double var2, double var4, int var6, BracketedRealFieldUnivariateSolver<T> var7);

    public Collection<FieldEventHandler<T>> getEventHandlers();

    public void clearEventHandlers();

    public FieldODEStateAndDerivative<T> getCurrentStepStart();

    public T getCurrentSignedStepsize();

    public void setMaxEvaluations(int var1);

    public int getMaxEvaluations();

    public int getEvaluations();

    public FieldODEStateAndDerivative<T> integrate(FieldExpandableODE<T> var1, FieldODEState<T> var2, T var3) throws NumberIsTooSmallException, MaxCountExceededException, NoBracketingException;
}

