/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.transform;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.UnivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NonMonotonicSequenceException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NotStrictlyPositiveException;
import com.nisovin.magicspells.shaded.org.apache.commons.transform.TransformType;

public interface RealTransformer {
    public double[] transform(double[] var1, TransformType var2) throws MathIllegalArgumentException;

    public double[] transform(UnivariateFunction var1, double var2, double var4, int var6, TransformType var7) throws NonMonotonicSequenceException, NotStrictlyPositiveException, MathIllegalArgumentException;
}

