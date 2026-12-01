/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateVectorFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.TooManyEvaluationsException;
import com.nisovin.magicspells.shaded.org.apache.commons.linear.RealMatrix;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.BaseMultivariateOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.ConvergenceChecker;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.OptimizationData;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.PointVectorValuePair;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector.ModelFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector.Target;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.nonlinear.vector.Weight;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public abstract class MultivariateVectorOptimizer
extends BaseMultivariateOptimizer<PointVectorValuePair> {
    private double[] target;
    private RealMatrix weightMatrix;
    private MultivariateVectorFunction model;

    protected MultivariateVectorOptimizer(ConvergenceChecker<PointVectorValuePair> checker) {
        super(checker);
    }

    protected double[] computeObjectiveValue(double[] params) {
        super.incrementEvaluationCount();
        return this.model.value(params);
    }

    @Override
    public PointVectorValuePair optimize(OptimizationData ... optData) throws TooManyEvaluationsException, DimensionMismatchException {
        return (PointVectorValuePair)super.optimize(optData);
    }

    public RealMatrix getWeight() {
        return this.weightMatrix.copy();
    }

    public double[] getTarget() {
        return (double[])this.target.clone();
    }

    public int getTargetSize() {
        return this.target.length;
    }

    @Override
    protected void parseOptimizationData(OptimizationData ... optData) {
        super.parseOptimizationData(optData);
        for (OptimizationData data : optData) {
            if (data instanceof ModelFunction) {
                this.model = ((ModelFunction)data).getModelFunction();
                continue;
            }
            if (data instanceof Target) {
                this.target = ((Target)data).getTarget();
                continue;
            }
            if (!(data instanceof Weight)) continue;
            this.weightMatrix = ((Weight)data).getWeight();
        }
        this.checkParameters();
    }

    private void checkParameters() {
        if (this.target.length != this.weightMatrix.getColumnDimension()) {
            throw new DimensionMismatchException(this.target.length, this.weightMatrix.getColumnDimension());
        }
    }
}

