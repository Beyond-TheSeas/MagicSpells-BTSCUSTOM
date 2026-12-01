/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff;

import com.nisovin.magicspells.shaded.org.apache.commons.Field;
import com.nisovin.magicspells.shaded.org.apache.commons.RealFieldElement;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldEquationsMapper;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.FieldODEStateAndDerivative;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff.ClassicalRungeKuttaFieldStepInterpolator;
import com.nisovin.magicspells.shaded.org.apache.commons.ode.nonstiff.RungeKuttaFieldIntegrator;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathArrays;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class ClassicalRungeKuttaFieldIntegrator<T extends RealFieldElement<T>>
extends RungeKuttaFieldIntegrator<T> {
    public ClassicalRungeKuttaFieldIntegrator(Field<T> field, T step) {
        super(field, "classical Runge-Kutta", step);
    }

    @Override
    public T[] getC() {
        RealFieldElement[] c = (RealFieldElement[])MathArrays.buildArray(this.getField(), 3);
        c[0] = (RealFieldElement)((RealFieldElement)this.getField().getOne()).multiply(0.5);
        c[1] = c[0];
        c[2] = (RealFieldElement)this.getField().getOne();
        return c;
    }

    @Override
    public T[][] getA() {
        RealFieldElement[][] a = (RealFieldElement[][])MathArrays.buildArray(this.getField(), 3, -1);
        for (int i = 0; i < a.length; ++i) {
            a[i] = (RealFieldElement[])MathArrays.buildArray(this.getField(), i + 1);
        }
        a[0][0] = this.fraction(1, 2);
        a[1][0] = (RealFieldElement)this.getField().getZero();
        a[1][1] = a[0][0];
        a[2][0] = (RealFieldElement)this.getField().getZero();
        a[2][1] = (RealFieldElement)this.getField().getZero();
        a[2][2] = (RealFieldElement)this.getField().getOne();
        return a;
    }

    @Override
    public T[] getB() {
        RealFieldElement[] b = (RealFieldElement[])MathArrays.buildArray(this.getField(), 4);
        b[0] = this.fraction(1, 6);
        b[1] = this.fraction(1, 3);
        b[2] = b[1];
        b[3] = b[0];
        return b;
    }

    @Override
    protected ClassicalRungeKuttaFieldStepInterpolator<T> createInterpolator(boolean forward, T[][] yDotK, FieldODEStateAndDerivative<T> globalPreviousState, FieldODEStateAndDerivative<T> globalCurrentState, FieldEquationsMapper<T> mapper) {
        return new ClassicalRungeKuttaFieldStepInterpolator(this.getField(), forward, yDotK, globalPreviousState, globalCurrentState, globalPreviousState, globalCurrentState, mapper);
    }
}

