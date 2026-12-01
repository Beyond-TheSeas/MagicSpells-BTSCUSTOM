/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.evaluation;

import com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.CentroidCluster;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.Cluster;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.Clusterable;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.clustering.DoublePoint;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.distance.DistanceMeasure;
import com.nisovin.magicspells.shaded.org.apache.commons.ml.distance.EuclideanDistance;
import java.util.List;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public abstract class ClusterEvaluator<T extends Clusterable> {
    private final DistanceMeasure measure;

    public ClusterEvaluator() {
        this(new EuclideanDistance());
    }

    public ClusterEvaluator(DistanceMeasure measure) {
        this.measure = measure;
    }

    public abstract double score(List<? extends Cluster<T>> var1);

    public boolean isBetterScore(double score1, double score2) {
        return score1 < score2;
    }

    protected double distance(Clusterable p1, Clusterable p2) {
        return this.measure.compute(p1.getPoint(), p2.getPoint());
    }

    protected Clusterable centroidOf(Cluster<T> cluster) {
        List<T> points = cluster.getPoints();
        if (points.isEmpty()) {
            return null;
        }
        if (cluster instanceof CentroidCluster) {
            return ((CentroidCluster)cluster).getCenter();
        }
        int dimension = ((Clusterable)points.get(0)).getPoint().length;
        double[] centroid = new double[dimension];
        for (Clusterable p : points) {
            double[] point = p.getPoint();
            for (int i = 0; i < centroid.length; ++i) {
                int n = i;
                centroid[n] = centroid[n] + point[i];
            }
        }
        int i = 0;
        while (i < centroid.length) {
            int n = i++;
            centroid[n] = centroid[n] / (double)points.size();
        }
        return new DoublePoint(centroid);
    }
}

