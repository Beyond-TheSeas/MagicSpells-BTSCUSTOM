/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.evaluation;

import com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.Cluster;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.Clusterable;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.evaluation.ClusterEvaluator;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.distance.DistanceMeasure;
import com.nisovin.magicspells.shaded.org.apache.commons.stat.descriptive.moment.Variance;
import java.util.List;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class SumOfClusterVariances<T extends Clusterable>
extends ClusterEvaluator<T> {
    public SumOfClusterVariances(DistanceMeasure measure) {
        super(measure);
    }

    @Override
    public double score(List<? extends Cluster<T>> clusters) {
        double varianceSum = 0.0;
        for (Cluster<T> cluster : clusters) {
            if (cluster.getPoints().isEmpty()) continue;
            Clusterable center = this.centroidOf(cluster);
            Variance stat = new Variance();
            for (Clusterable point : cluster.getPoints()) {
                stat.increment(this.distance(point, center));
            }
            varianceSum += stat.getResult();
        }
        return varianceSum;
    }
}

