/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.interval;

import com.nisovin.magicspells.shaded.org.apache.commons.distribution.NormalDistribution;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.interval.BinomialConfidenceInterval;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.interval.ConfidenceInterval;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.interval.IntervalUtils;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class AgrestiCoullInterval
implements BinomialConfidenceInterval {
    public ConfidenceInterval createInterval(int numberOfTrials, int numberOfSuccesses, double confidenceLevel) {
        IntervalUtils.checkParameters(numberOfTrials, numberOfSuccesses, confidenceLevel);
        double alpha = (1.0 - confidenceLevel) / 2.0;
        NormalDistribution normalDistribution = new NormalDistribution();
        double z = normalDistribution.inverseCumulativeProbability(1.0 - alpha);
        double zSquared = FastMath.pow(z, 2);
        double modifiedNumberOfTrials = (double)numberOfTrials + zSquared;
        double modifiedSuccessesRatio = 1.0 / modifiedNumberOfTrials * ((double)numberOfSuccesses + 0.5 * zSquared);
        double difference = z * FastMath.sqrt(1.0 / modifiedNumberOfTrials * modifiedSuccessesRatio * (1.0 - modifiedSuccessesRatio));
        return new ConfidenceInterval(modifiedSuccessesRatio - difference, modifiedSuccessesRatio + difference, confidenceLevel);
    }
}

