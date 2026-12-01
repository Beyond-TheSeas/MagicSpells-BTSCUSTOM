/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optimization.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalStateException;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.GoalType;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.PointValuePair;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.linear.LinearConstraint;
import com.nisovin.magicspells.shaded.org.apache.commons.optimization.linear.LinearObjectiveFunction;
import java.util.Collection;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
@Deprecated
public interface LinearOptimizer {
    public void setMaxIterations(int var1);

    public int getMaxIterations();

    public int getIterations();

    public PointValuePair optimize(LinearObjectiveFunction var1, Collection<LinearConstraint> var2, GoalType var3, boolean var4) throws MathIllegalStateException;
}

