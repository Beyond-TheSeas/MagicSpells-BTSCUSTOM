/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.twod;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.threed.Vector3D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.AbstractSubHyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Hyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Region;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.SubHyperplane;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.oned.Arc;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.oned.ArcsSet;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.oned.Sphere1D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.twod.Circle;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.spherical.twod.Sphere2D;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class SubCircle
extends AbstractSubHyperplane<Sphere2D, Sphere1D> {
    public SubCircle(Hyperplane<Sphere2D> hyperplane, Region<Sphere1D> remainingRegion) {
        super(hyperplane, remainingRegion);
    }

    @Override
    protected AbstractSubHyperplane<Sphere2D, Sphere1D> buildNew(Hyperplane<Sphere2D> hyperplane, Region<Sphere1D> remainingRegion) {
        return new SubCircle(hyperplane, remainingRegion);
    }

    @Override
    public SubHyperplane.SplitSubHyperplane<Sphere2D> split(Hyperplane<Sphere2D> hyperplane) {
        Circle thisCircle = (Circle)this.getHyperplane();
        Circle otherCircle = (Circle)hyperplane;
        double angle = Vector3D.angle(thisCircle.getPole(), otherCircle.getPole());
        if (angle < thisCircle.getTolerance() || angle > Math.PI - thisCircle.getTolerance()) {
            return new SubHyperplane.SplitSubHyperplane<Sphere2D>(null, null);
        }
        Arc arc = thisCircle.getInsideArc(otherCircle);
        ArcsSet.Split split = ((ArcsSet)this.getRemainingRegion()).split(arc);
        ArcsSet plus2 = split.getPlus();
        ArcsSet minus2 = split.getMinus();
        return new SubHyperplane.SplitSubHyperplane<Sphere2D>(plus2 == null ? null : new SubCircle(thisCircle.copySelf(), plus2), minus2 == null ? null : new SubCircle(thisCircle.copySelf(), minus2));
    }
}

