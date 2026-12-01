/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.Euclidean1D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.OrientedPoint;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.AbstractSubHyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Hyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Region;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.SubHyperplane;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class SubOrientedPoint
extends AbstractSubHyperplane<Euclidean1D, Euclidean1D> {
    public SubOrientedPoint(Hyperplane<Euclidean1D> hyperplane, Region<Euclidean1D> remainingRegion) {
        super(hyperplane, remainingRegion);
    }

    @Override
    public double getSize() {
        return 0.0;
    }

    @Override
    public boolean isEmpty() {
        return false;
    }

    @Override
    protected AbstractSubHyperplane<Euclidean1D, Euclidean1D> buildNew(Hyperplane<Euclidean1D> hyperplane, Region<Euclidean1D> remainingRegion) {
        return new SubOrientedPoint(hyperplane, remainingRegion);
    }

    @Override
    public SubHyperplane.SplitSubHyperplane<Euclidean1D> split(Hyperplane<Euclidean1D> hyperplane) {
        double global = hyperplane.getOffset(((OrientedPoint)this.getHyperplane()).getLocation());
        if (global < -1.0E-10) {
            return new SubHyperplane.SplitSubHyperplane<Euclidean1D>(null, this);
        }
        if (global > 1.0E-10) {
            return new SubHyperplane.SplitSubHyperplane<Euclidean1D>(this, null);
        }
        return new SubHyperplane.SplitSubHyperplane<Euclidean1D>(null, null);
    }
}

