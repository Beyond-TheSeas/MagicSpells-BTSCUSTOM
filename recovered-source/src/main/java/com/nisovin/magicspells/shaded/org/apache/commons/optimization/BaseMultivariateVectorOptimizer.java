/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateVectorFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.BaseOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.PointVectorValuePair;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public interface BaseMultivariateVectorOptimizer<FUNC extends MultivariateVectorFunction>
extends BaseOptimizer<PointVectorValuePair> {
    @Deprecated
    public PointVectorValuePair optimize(int var1, FUNC var2, double[] var3, double[] var4, double[] var5);
}

