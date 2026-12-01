/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.TooManyIterationsException;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.ConvergenceChecker;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.OptimizationData;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.PointValuePair;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.linear.LinearConstraint;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.linear.LinearConstraintSet;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.linear.LinearObjectiveFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.linear.NonNegativeConstraint;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.scalar.MultivariateOptimizer;
import java.util.Collection;
import java.util.Collections;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public abstract class LinearOptimizer
extends MultivariateOptimizer {
    private LinearObjectiveFunction function;
    private Collection<LinearConstraint> linearConstraints;
    private boolean nonNegative;

    protected LinearOptimizer() {
        super((ConvergenceChecker<PointValuePair>)null);
    }

    protected boolean isRestrictedToNonNegative() {
        return this.nonNegative;
    }

    protected LinearObjectiveFunction getFunction() {
        return this.function;
    }

    protected Collection<LinearConstraint> getConstraints() {
        return Collections.unmodifiableCollection(this.linearConstraints);
    }

    @Override
    public PointValuePair optimize(OptimizationData ... optData) throws TooManyIterationsException {
        return super.optimize(optData);
    }

    @Override
    protected void parseOptimizationData(OptimizationData ... optData) {
        super.parseOptimizationData(optData);
        for (OptimizationData data : optData) {
            if (data instanceof LinearObjectiveFunction) {
                this.function = (LinearObjectiveFunction)data;
                continue;
            }
            if (data instanceof LinearConstraintSet) {
                this.linearConstraints = ((LinearConstraintSet)data).getConstraints();
                continue;
            }
            if (!(data instanceof NonNegativeConstraint)) continue;
            this.nonNegative = ((NonNegativeConstraint)data).isRestrictedToNonNegative();
        }
    }
}

