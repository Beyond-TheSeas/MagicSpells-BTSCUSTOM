/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff;

import com.nisovin.magicspells.shaded.org.apache.commons.Field;
import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldEquationsMapper;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldODEStateAndDerivative;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff.EulerFieldStepInterpolator;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff.RungeKuttaFieldIntegrator;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathArrays;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class EulerFieldIntegrator<T extends RealFieldElement<T>>
extends RungeKuttaFieldIntegrator<T> {
    public EulerFieldIntegrator(Field<T> field, T step) {
        super(field, "Euler", step);
    }

    @Override
    public T[] getC() {
        return (RealFieldElement[])MathArrays.buildArray(this.getField(), 0);
    }

    @Override
    public T[][] getA() {
        return (RealFieldElement[][])MathArrays.buildArray(this.getField(), 0, 0);
    }

    @Override
    public T[] getB() {
        RealFieldElement[] b = (RealFieldElement[])MathArrays.buildArray(this.getField(), 1);
        b[0] = (RealFieldElement)this.getField().getOne();
        return b;
    }

    @Override
    protected EulerFieldStepInterpolator<T> createInterpolator(boolean forward, T[][] yDotK, FieldODEStateAndDerivative<T> globalPreviousState, FieldODEStateAndDerivative<T> globalCurrentState, FieldEquationsMapper<T> mapper) {
        return new EulerFieldStepInterpolator(this.getField(), forward, yDotK, globalPreviousState, globalCurrentState, globalPreviousState, globalCurrentState, mapper);
    }
}

