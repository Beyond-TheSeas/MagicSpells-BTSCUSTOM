/*
 * Decompiled with CFR.
 */
package com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned;

import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Point;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.Vector;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.Euclidean1D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.IntervalsSet;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.SubOrientedPoint;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.euclidean.oned.Vector1D;
import com.nisovin.magicspells.shaded.org.apache.commons.geometry.partitioning.Hyperplane;

/*
 * This class specifies class file version 49.0 but uses Java 6 signatures.  Assumed Java 6.
 */
public class OrientedPoint
implements Hyperplane<Euclidean1D> {
    private static final double DEFAULT_TOLERANCE = 1.0E-10;
    private Vector1D location;
    private boolean direct;
    private final double tolerance;

    public OrientedPoint(Vector1D location, boolean direct, double tolerance) {
        this.location = location;
        this.direct = direct;
        this.tolerance = tolerance;
    }

    @Deprecated
    public OrientedPoint(Vector1D location, boolean direct) {
        this(location, direct, 1.0E-10);
    }

    public OrientedPoint copySelf() {
        return this;
    }

    @Override
    public double getOffset(Vector<Euclidean1D> vector) {
        return this.getOffset((Point<Euclidean1D>)vector);
    }

    @Override
    public double getOffset(Point<Euclidean1D> point) {
        double delta = ((Vector1D)point).getX() - this.location.getX();
        return this.direct ? delta : -delta;
    }

    public SubOrientedPoint wholeHyperplane() {
        return new SubOrientedPoint(this, null);
    }

    public IntervalsSet wholeSpace() {
        return new IntervalsSet(this.tolerance);
    }

    @Override
    public boolean sameOrientationAs(Hyperplane<Euclidean1D> other) {
        return !(this.direct ^ ((OrientedPoint)other).direct);
    }

    @Override
    public Point<Euclidean1D> project(Point<Euclidean1D> point) {
        return this.location;
    }

    @Override
    public double getTolerance() {
        return this.tolerance;
    }

    public Vector1D getLocation() {
        return this.location;
    }

    public boolean isDirect() {
        return this.direct;
    }

    public void revertSelf() {
        this.direct = !this.direct;
    }
}

