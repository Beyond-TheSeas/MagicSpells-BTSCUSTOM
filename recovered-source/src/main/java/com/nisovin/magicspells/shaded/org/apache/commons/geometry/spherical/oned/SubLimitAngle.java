/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.oned;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.AbstractSubHyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Hyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Region;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.SubHyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.oned.LimitAngle;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.oned.Sphere1D;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class SubLimitAngle
extends AbstractSubHyperplane<Sphere1D, Sphere1D> {
    public SubLimitAngle(Hyperplane<Sphere1D> hyperplane, Region<Sphere1D> remainingRegion) {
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
    protected AbstractSubHyperplane<Sphere1D, Sphere1D> buildNew(Hyperplane<Sphere1D> hyperplane, Region<Sphere1D> remainingRegion) {
        return new SubLimitAngle(hyperplane, remainingRegion);
    }

    @Override
    public SubHyperplane.SplitSubHyperplane<Sphere1D> split(Hyperplane<Sphere1D> hyperplane) {
        double global = hyperplane.getOffset(((LimitAngle)this.getHyperplane()).getLocation());
        return global < -1.0E-10 ? new SubHyperplane.SplitSubHyperplane<Sphere1D>(null, this) : new SubHyperplane.SplitSubHyperplane<Sphere1D>(this, null);
    }
}

