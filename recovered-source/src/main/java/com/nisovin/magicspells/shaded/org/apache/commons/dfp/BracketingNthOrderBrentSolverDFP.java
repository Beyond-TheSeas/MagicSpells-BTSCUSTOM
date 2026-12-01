/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.dfp;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.RealFieldUnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.AllowedSolution;
import com.nisovin.magicspells.shaded.org.apache.commons.analysis.solvers.FieldBracketingNthOrderBrentSolver;
import com.nisovin.magicspells.shaded.org.apache.commons.dfp.Dfp;
import com.nisovin.magicspells.shaded.org.apache.commons.dfp.UnivariateDfpFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NoBracketingException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooSmallException;
import com.nisovin.magicspells.shaded.org.apache.commons.util.MathUtils;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public class BracketingNthOrderBrentSolverDFP
extends FieldBracketingNthOrderBrentSolver<Dfp> {
    public BracketingNthOrderBrentSolverDFP(Dfp relativeAccuracy, Dfp absoluteAccuracy, Dfp functionValueAccuracy, int maximalOrder) throws NumberIsTooSmallException {
        super(relativeAccuracy, absoluteAccuracy, functionValueAccuracy, maximalOrder);
    }

    @Override
    public Dfp getAbsoluteAccuracy() {
        return (Dfp)super.getAbsoluteAccuracy();
    }

    @Override
    public Dfp getRelativeAccuracy() {
        return (Dfp)super.getRelativeAccuracy();
    }

    @Override
    public Dfp getFunctionValueAccuracy() {
        return (Dfp)super.getFunctionValueAccuracy();
    }

    public Dfp solve(int maxEval, UnivariateDfpFunction f, Dfp min, Dfp max, AllowedSolution allowedSolution) throws NullArgumentException, NoBracketingException {
        return this.solve(maxEval, f, min, max, min.add(max).divide(2), allowedSolution);
    }

    public Dfp solve(int maxEval, final UnivariateDfpFunction f, Dfp min, Dfp max, Dfp startValue, AllowedSolution allowedSolution) throws NullArgumentException, NoBracketingException {
        MathUtils.checkNotNull(f);
        RealFieldUnivariateFunction<Dfp> fieldF = new RealFieldUnivariateFunction<Dfp>(){

            @Override
            public Dfp value(Dfp x) {
                return f.value(x);
            }
        };
        return this.solve(maxEval, fieldF, min, max, startValue, allowedSolution);
    }
}

