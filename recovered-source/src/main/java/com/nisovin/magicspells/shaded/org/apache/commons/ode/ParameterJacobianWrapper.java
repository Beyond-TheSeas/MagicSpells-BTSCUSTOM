/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.DimensionMismatchException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MaxCountExceededException;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FirstOrderDifferentialEquations;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.ParameterConfiguration;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.ParameterJacobianProvider;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.ParameterizedODE;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
class ParameterJacobianWrapper
implements ParameterJacobianProvider {
    private final FirstOrderDifferentialEquations fode;
    private final ParameterizedODE pode;
    private final Map<String, Double> hParam;

    ParameterJacobianWrapper(FirstOrderDifferentialEquations fode, ParameterizedODE pode, ParameterConfiguration[] paramsAndSteps) {
        this.fode = fode;
        this.pode = pode;
        this.hParam = new HashMap<String, Double>();
        for (ParameterConfiguration param : paramsAndSteps) {
            String name = param.getParameterName();
            if (!pode.isSupported(name)) continue;
            this.hParam.put(name, param.getHP());
        }
    }

    @Override
    public Collection<String> getParametersNames() {
        return this.pode.getParametersNames();
    }

    @Override
    public boolean isSupported(String name) {
        return this.pode.isSupported(name);
    }

    @Override
    public void computeParameterJacobian(double t, double[] y, double[] yDot, String paramName, double[] dFdP) throws DimensionMismatchException, MaxCountExceededException {
        int n = this.fode.getDimension();
        if (this.pode.isSupported(paramName)) {
            double[] tmpDot = new double[n];
            double p = this.pode.getParameter(paramName);
            double hP = this.hParam.get(paramName);
            this.pode.setParameter(paramName, p + hP);
            this.fode.computeDerivatives(t, y, tmpDot);
            for (int i = 0; i < n; ++i) {
                dFdP[i] = (tmpDot[i] - yDot[i]) / hP;
            }
            this.pode.setParameter(paramName, p);
        } else {
            Arrays.fill(dFdP, 0, n, 0.0);
        }
    }
}

