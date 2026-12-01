/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.fitting;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateMatrixFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateVectorFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.ParametricUnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.fitting.WeightedObservedPoint;
import com.nisovin.magicspells.shaded.org.apache.commons.fitting.leastsquares.LeastSquaresOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.fitting.leastsquares.LeastSquaresProblem;
import com.nisovin.magicspells.shaded.org.apache.commons.fitting.leastsquares.LevenbergMarquardtOptimizer;
import java.util.Collection;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public abstract class AbstractCurveFitter {
    public double[] fit(Collection<WeightedObservedPoint> points) {
        return this.getOptimizer().optimize(this.getProblem(points)).getPoint().toArray();
    }

    protected LeastSquaresOptimizer getOptimizer() {
        return new LevenbergMarquardtOptimizer();
    }

    protected abstract LeastSquaresProblem getProblem(Collection<WeightedObservedPoint> var1);

    /*
     * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
     */
    protected static class TheoreticalValuesFunction {
        private final ParametricUnivariateFunction f;
        private final double[] points;

        public TheoreticalValuesFunction(ParametricUnivariateFunction f, Collection<WeightedObservedPoint> observations) {
            this.f = f;
            int len = observations.size();
            this.points = new double[len];
            int i = 0;
            for (WeightedObservedPoint obs : observations) {
                this.points[i++] = obs.getX();
            }
        }

        public MultivariateVectorFunction getModelFunction() {
            return new MultivariateVectorFunction(){

                public double[] value(double[] p) {
                    int len = TheoreticalValuesFunction.this.points.length;
                    double[] values2 = new double[len];
                    for (int i = 0; i < len; ++i) {
                        values2[i] = TheoreticalValuesFunction.this.f.value(TheoreticalValuesFunction.this.points[i], p);
                    }
                    return values2;
                }
            };
        }

        public MultivariateMatrixFunction getModelFunctionJacobian() {
            return new MultivariateMatrixFunction(){

                public double[][] value(double[] p) {
                    int len = TheoreticalValuesFunction.this.points.length;
                    double[][] jacobian = new double[len][];
                    for (int i = 0; i < len; ++i) {
                        jacobian[i] = TheoreticalValuesFunction.this.f.gradient(TheoreticalValuesFunction.this.points[i], p);
                    }
                    return jacobian;
                }
            };
        }
    }
}

