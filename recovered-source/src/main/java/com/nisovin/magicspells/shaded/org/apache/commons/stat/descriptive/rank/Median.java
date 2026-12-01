/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.rank;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.MathIllegalArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.exception.NullArgumentException;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.rank.Percentile;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.ranking.NaNStrategy;
import com.nisovin.magicspells.shaded.org.apache.commons.util.KthSelector;
import java.io.Serializable;

public class Median
extends Percentile
implements Serializable {
    private static final long serialVersionUID = -3961477041290915687L;
    private static final double FIXED_QUANTILE_50 = 50.0;

    public Median() {
        super(50.0);
    }

    public Median(Median original) throws NullArgumentException {
        super(original);
    }

    private Median(Percentile.EstimationType estimationType, NaNStrategy nanStrategy, KthSelector kthSelector) throws MathIllegalArgumentException {
        super(50.0, estimationType, nanStrategy, kthSelector);
    }

    public Median withEstimationType(Percentile.EstimationType newEstimationType) {
        return new Median(newEstimationType, this.getNaNStrategy(), this.getKthSelector());
    }

    public Median withNaNStrategy(NaNStrategy newNaNStrategy) {
        return new Median(this.getEstimationType(), newNaNStrategy, this.getKthSelector());
    }

    public Median withKthSelector(KthSelector newKthSelector) {
        return new Median(this.getEstimationType(), this.getNaNStrategy(), newKthSelector);
    }
}

