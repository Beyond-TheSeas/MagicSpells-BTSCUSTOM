/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.optim.linear;

import com.nisovin.magicspells.shaded.org.apache.commons.optim.OptimizationData;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.PointValuePair;
import com.nisovin.magicspells.shaded.org.apache.commons.optim.linear.SimplexTableau;

public class SolutionCallback
implements OptimizationData {
    private SimplexTableau tableau;

    void setTableau(SimplexTableau tableau) {
        this.tableau = tableau;
    }

    public PointValuePair getSolution() {
        return this.tableau != null ? this.tableau.getSolution() : null;
    }

    public boolean isSolutionOptimal() {
        return this.tableau != null ? this.tableau.isOptimal() : false;
    }
}

