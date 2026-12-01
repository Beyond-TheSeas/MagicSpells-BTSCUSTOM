/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.stat.interval;

import com.nisovin.magicspells.shaded.org.apache.commons.distribution.NormalDistribution;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.interval.BinomialConfidenceInterval;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.interval.ConfidenceInterval;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.interval.IntervalUtils;
import com.nisovin.magicspells.shaded.org.apache.commons.util.FastMath;

public class NormalApproximationInterval
implements BinomialConfidenceInterval {
    public ConfidenceInterval createInterval(int numberOfTrials, int numberOfSuccesses, double confidenceLevel) {
        IntervalUtils.checkParameters(numberOfTrials, numberOfSuccesses, confidenceLevel);
        double mean = (double)numberOfSuccesses / (double)numberOfTrials;
        double alpha = (1.0 - confidenceLevel) / 2.0;
        NormalDistribution normalDistribution = new NormalDistribution();
        double difference = normalDistribution.inverseCumulativeProbability(1.0 - alpha) * FastMath.sqrt(1.0 / (double)numberOfTrials * mean * (1.0 - mean));
        return new ConfidenceInterval(mean - difference, mean + difference, confidenceLevel);
    }
}

