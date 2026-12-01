/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.genetics;

import com.nisovin.magicspells.shaded.org.apache.commons.exception.NumberIsTooSmallException;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.Population;
import com.nisovin.magicspells.shaded.org.apache.commons.genetics.StoppingCondition;
import java.util.concurrent.TimeUnit;

public class FixedElapsedTime
implements StoppingCondition {
    private final long maxTimePeriod;
    private long endTime = -1L;

    public FixedElapsedTime(long maxTime) throws NumberIsTooSmallException {
        this(maxTime, TimeUnit.SECONDS);
    }

    public FixedElapsedTime(long maxTime, TimeUnit unit) throws NumberIsTooSmallException {
        if (maxTime < 0L) {
            throw new NumberIsTooSmallException(maxTime, (Number)0, true);
        }
        this.maxTimePeriod = unit.toNanos(maxTime);
    }

    public boolean isSatisfied(Population population) {
        if (this.endTime < 0L) {
            this.endTime = System.nanoTime() + this.maxTimePeriod;
        }
        return System.nanoTime() >= this.endTime;
    }
}

