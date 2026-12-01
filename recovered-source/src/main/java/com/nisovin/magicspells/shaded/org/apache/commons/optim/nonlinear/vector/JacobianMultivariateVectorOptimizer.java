/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateMatrixFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.TooManyEvaluationsException;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.ConvergenceChecker;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.OptimizationData;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.PointVectorValuePair;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector.ModelFunctionJacobian;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector.MultivariateVectorOptimizer;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public abstract class JacobianMultivariateVectorOptimizer
extends MultivariateVectorOptimizer {
    private MultivariateMatrixFunction jacobian;

    protected JacobianMultivariateVectorOptimizer(ConvergenceChecker<PointVectorValuePair> checker) {
        super(checker);
    }

    protected double[][] computeJacobian(double[] params) {
        return this.jacobian.value(params);
    }

    @Override
    public PointVectorValuePair optimize(OptimizationData ... optData) throws TooManyEvaluationsException, DimensionMismatchException {
        return super.optimize(optData);
    }

    @Override
    protected void parseOptimizationData(OptimizationData ... optData) {
        super.parseOptimizationData(optData);
        for (OptimizationData data : optData) {
            if (!(data instanceof ModelFunctionJacobian)) continue;
            this.jacobian = ((ModelFunctionJacobian)data).getModelFunctionJacobian();
            break;
        }
    }
}

