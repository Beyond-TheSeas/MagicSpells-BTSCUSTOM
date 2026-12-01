/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization;

import com.nisovin.magicspells.shaded.org.apache.commons.analysis.MultivariateFunction;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.BaseMultivariateOptimizer;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.GoalType;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.PointValuePair;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public interface BaseMultivariateSimpleBoundsOptimizer<FUNC extends MultivariateFunction>
extends BaseMultivariateOptimizer<FUNC> {
    public PointValuePair optimize(int var1, FUNC var2, GoalType var3, double[] var4, double[] var5, double[] var6);
}

