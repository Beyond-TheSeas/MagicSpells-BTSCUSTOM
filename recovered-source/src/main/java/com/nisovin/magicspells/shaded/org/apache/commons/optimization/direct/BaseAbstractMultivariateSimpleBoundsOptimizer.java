/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization.direct;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.BaseMultivariateOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.BaseMultivariateSimpleBoundsOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.ConvergenceChecker;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.GoalType;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.InitialGuess;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.PointValuePair;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.SimpleBounds;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.direct.BaseAbstractMultivariateOptimizer;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public abstract class BaseAbstractMultivariateSimpleBoundsOptimizer<FUNC extends MultivariateFunction>
extends BaseAbstractMultivariateOptimizer<FUNC>
implements BaseMultivariateOptimizer<FUNC>,
BaseMultivariateSimpleBoundsOptimizer<FUNC> {
    @Deprecated
    protected BaseAbstractMultivariateSimpleBoundsOptimizer() {
    }

    protected BaseAbstractMultivariateSimpleBoundsOptimizer(ConvergenceChecker<PointValuePair> checker) {
        super(checker);
    }

    @Override
    public PointValuePair optimize(int maxEval, FUNC f, GoalType goalType, double[] startPoint) {
        return super.optimizeInternal(maxEval, f, goalType, new InitialGuess(startPoint));
    }

    @Override
    public PointValuePair optimize(int maxEval, FUNC f, GoalType goalType, double[] startPoint, double[] lower, double[] upper) {
        return super.optimizeInternal(maxEval, f, goalType, new InitialGuess(startPoint), new SimpleBounds(lower, upper));
    }
}

